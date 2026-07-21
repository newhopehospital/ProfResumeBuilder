package com.profresumebuilder.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Serves a lightweight HTML fallback for non-API routes so local development
 * does not fail when the bundled frontend assets are not present in Spring's
 * static resources.
 */
@Controller
public class FrontendController {

    @GetMapping(value = {"/", "/{path:^(?!api|static|assets|.*\\..*$).*$}"})
    public ResponseEntity<String> forward(HttpServletRequest request) {
        return ResponseEntity.ok(buildPage(request.getRequestURI()));
    }

    @RequestMapping(value = "/{path:^(?!api|static|assets|.*\\..*$).*$}/**")
    public ResponseEntity<String> forwardNested(HttpServletRequest request) {
        return ResponseEntity.ok(buildPage(request.getRequestURI()));
    }

    private String buildPage(String path) {
        String safePath = path == null || path.isBlank() ? "/" : path;
        return """
                <!doctype html>
                <html lang=\"en\">
                <head>
                  <meta charset=\"utf-8\" />
                  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1\" />
                  <title>ProfResumeBuilder</title>
                  <style>
                    body { font-family: Arial, sans-serif; margin: 2rem; color: #111; }
                    code { background: #f3f3f3; padding: 0.15rem 0.3rem; border-radius: 4px; }
                  </style>
                </head>
                <body>
                  <h1>ProfResumeBuilder backend is running.</h1>
                  <p>The API is available at <code>/api</code> and the frontend is expected on <code>http://localhost:3000</code>.</p>
                  <p>Requested route: <code>%s</code></p>
                </body>
                </html>
                """.formatted(safePath);
    }
}
