package inventorysystem.util;

public final class Validator {
    private Validator() { }

    public static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }

    public static int parseNonNegativeInt(String value, String field) {
        String text = requireText(value, field);
        int n;
        try {
            n = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
        if (n < 0) {
            throw new ValidationException(field + " cannot be negative.");
        }
        return n;
    }

    public static int parsePositiveInt(String value, String field) {
        int n = parseNonNegativeInt(value, field);
        if (n == 0) {
            throw new ValidationException(field + " must be greater than 0.");
        }
        return n;
    }

    public static double parseNonNegativeDouble(String value, String field) {
        String text = requireText(value, field);
        double d;
        try {
            d = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw new ValidationException(field + " must be a number.");
        }
        if (d < 0) {
            throw new ValidationException(field + " cannot be negative.");
        }
        return d;
    }

    public static String requirePhone(String value, String field) {
        String text = requireText(value, field);
        if (!text.matches("[0-9+\\-\\s]{7,20}")) {
            throw new ValidationException(field + " must be a valid phone number (digits, + and - only).");
        }
        return text;
    }

    public static boolean isActive(Object status) {
        if (status == null) {
            throw new ValidationException("Status is required.");
        }
        return "Active".equals(status);
    }
}
