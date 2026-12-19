# два «компьютера»
sudo ip netns add client
sudo ip netns add backend

# провод client <-> шлюз
sudo ip link add vc type veth peer name vc-ns
sudo ip link set vc-ns netns client
sudo ip addr add 10.16.4.10/24 dev vc
sudo ip link set vc up
sudo ip netns exec client ip addr add 10.16.4.2/24 dev vc-ns
sudo ip netns exec client ip link set vc-ns up

# провод backend <-> шлюз
sudo ip link add vb type veth peer name vb-ns
sudo ip link set vb-ns netns backend
sudo ip addr add 192.168.1.254/24 dev vb
sudo ip link set vb up
sudo ip netns exec backend ip addr add 192.168.1.1/24 dev vb-ns
sudo ip netns exec backend ip link set vb-ns up
sudo ip netns exec backend ip route add default via 192.168.1.254   # шлюз для бэкенда

# петлевые интерфейсы
sudo ip netns exec client ip link set lo up
sudo ip netns exec backend ip link set lo up
sudo sysctl -w net.ipv4.ip_forward=1
sudo iptables -t nat -A PREROUTING -p tcp --dport 3000 \
     -j DNAT --to-destination 192.168.1.1:8888
