package ua.edu.nuos.web_lab4_jdbc.util;

import jakarta.servlet.http.HttpServletRequest;

// повідомлення після дії: зберігається в сесії до наступного показу сторінки (після redirect)
public class Flash {
    private Flash() {
    }

    public static void success(HttpServletRequest req, String message) {
        req.getSession().setAttribute("successMessage", message);
    }

    public static void error(HttpServletRequest req, String message) {
        req.getSession().setAttribute("errorMessage", message);
    }

    // переносить повідомлення із сесії в запит, щоб воно показалось лише один раз
    public static void moveToRequest(HttpServletRequest req) {
        for (String name : new String[]{"successMessage", "errorMessage"}) {
            Object message = req.getSession().getAttribute(name);
            if (message != null) {
                req.setAttribute(name, message);
                req.getSession().removeAttribute(name);
            }
        }
    }
}
