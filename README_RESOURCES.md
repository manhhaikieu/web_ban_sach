# Static Resources Guide

Automatic download of Bootstrap and jQuery failed due to environment execution restrictions.
The application has been configured to use CDN links to ensure functionality.

If you wish to use local resources, please download the following files manually:

1. **Bootstrap CSS**
   - URL: https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/css/bootstrap.min.css
   - Save to: `src/main/resources/static/css/bootstrap.min.css`

2. **Bootstrap JS**
   - URL: https://cdn.jsdelivr.net/npm/bootstrap@5.3.0-alpha1/dist/js/bootstrap.min.js
   - Save to: `src/main/resources/static/js/bootstrap.min.js`

3. **jQuery**
   - URL: https://code.jquery.com/jquery-3.7.0.min.js
   - Save to: `src/main/resources/static/js/jquery-3.7.0.min.js`

## Updating Layout

After downloading, update `src/main/resources/templates/layout.html`:

**CSS Section (Head):**
```html
<link th:fragment="link-css" rel="stylesheet" th:href="@{/css/bootstrap.min.css}">
```

**JS Section (Footer):**
```html
<script th:src="@{/js/bootstrap.min.js}"></script>
<script th:src="@{/js/jquery-3.7.0.min.js}"></script>
```
