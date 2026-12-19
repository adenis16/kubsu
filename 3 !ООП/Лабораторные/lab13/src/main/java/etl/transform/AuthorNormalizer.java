package etl.transform;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthorNormalizer {
    private static final String SURNAME = "([А-ЯЁ][а-яё]+(?:-[А-ЯЁ][а-яё]+)?)";
    private static final String INITIALS = "([А-ЯЁ])\\.\\s*([А-ЯЁ])\\.?";
    private static final Pattern SURNAME_FIRST = Pattern.compile(SURNAME + "\\s+" + INITIALS);
    private static final Pattern INITIALS_FIRST = Pattern.compile(INITIALS + "\\s+" + SURNAME);
    private static final Pattern FULL_NAME = Pattern.compile(SURNAME + " " + SURNAME + " " + SURNAME);
    private static final Pattern PATRONYMIC = Pattern.compile(".*(?:ич|овна|евна|ична|инична)");

    public String normalize(String input) {
        if (input == null || input.isBlank()) {
            return "Неизвестен";
        }

        String name = input.strip().replaceAll("(?U)\\s+", " ");
        Matcher match = SURNAME_FIRST.matcher(name);
        if (match.matches()) {
            return format(match.group(1), match.group(2), match.group(3));
        }

        match = INITIALS_FIRST.matcher(name);
        if (match.matches()) {
            return format(match.group(3), match.group(1), match.group(2));
        }

        match = FULL_NAME.matcher(name);
        if (match.matches()) {
            String first = match.group(1);
            String second = match.group(2);
            String third = match.group(3);

            // Если отчество стоит посередине, фамилия стоит в конце.
            if (PATRONYMIC.matcher(second).matches() && !PATRONYMIC.matcher(third).matches()) {
                return format(third, first, second);
            }
            return format(first, second, third);
        }

        return name;
    }

    private String format(String surname, String name, String patronymic) {
        return surname + " " + name.charAt(0) + "." + patronymic.charAt(0) + ".";
    }
}
