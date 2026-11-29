<#-- developer-theme/template.ftl -->
<#macro registrationLayout>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>${(realm.displayName)!'AppVerse'} - ${section?cap_first}</title>
    <style>
        body {
            margin: 0;
            font-family: Arial, sans-serif;
            background: linear-gradient(135deg, #2e3b55, #1e2a38);
            color: #fff;
            display: flex;
            justify-content: center;
            align-items: center;
            min-height: 100vh;
        }
        .container {
            background: rgba(255, 255, 255, 0.08);
            padding: 2rem;
            border-radius: 12px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.4);
            width: 100%;
            max-width: 420px;
        }
        h2 {
            margin-bottom: 1rem;
            font-size: 1.5rem;
            text-align: center;
        }
        form {
            display: flex;
            flex-direction: column;
            gap: 1rem;
        }
        label {
            font-size: 0.9rem;
            margin-bottom: 0.2rem;
        }
        input {
            padding: 0.6rem;
            border: none;
            border-radius: 6px;
            outline: none;
            font-size: 1rem;
        }
        input:focus {
            box-shadow: 0 0 0 2px #3a9fff;
        }
        button {
            padding: 0.7rem;
            background: #3a9fff;
            border: none;
            border-radius: 6px;
            font-size: 1rem;
            font-weight: bold;
            cursor: pointer;
            transition: background 0.2s ease;
        }
        button:hover {
            background: #2c82e0;
        }
        .link {
            margin-top: 1rem;
            text-align: center;
        }
        .link a {
            color: #3a9fff;
            text-decoration: none;
        }
        .link a:hover {
            text-decoration: underline;
        }
    :root {
  --bg: #f4f3ef;
  --bg-secondary: #f8f7f4;
  --background: #f4f3ef;
  --card: #ffffff;
  --border: #e2e0da;
  --text-primary: #252a30;
  --text-secondary: #4b535b;
  --text-muted: #62686e;
  --accent: #287c79;
  --accent-light: #216764;
  --accent-hover: #216764;
  --input-bg: #ffffff;
  --input-background: #ffffff;
  --error-bg: #fbe9e9;
  --error-background: #fbe9e9;
  --error-border: #efcaca;
  --error-text: #b4232d;
}
html, body {
  min-height: 100%;
  background: #f4f3ef !important;
  background-image: none !important;
  color: #252a30 !important;
  font-family: "Segoe UI", Arial, sans-serif !important;
}
body::before, body::after, .background-grid, .glow, .visual-glow {
  display: none !important;
  background-image: none !important;
  box-shadow: none !important;
}
.login-wrapper, .register-wrapper, .register-container {
  background: transparent !important;
}
.card, .container {
  background: #ffffff !important;
  color: #252a30 !important;
  border: 1px solid #e2e0da !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 24px rgba(34, 38, 43, 0.10) !important;
  backdrop-filter: none !important;
}
h1, h2, h3, .brand-name, .subtitle, .description, label {
  color: #252a30;
}
p, .footer, .bottom-text, .brand-subtitle {
  color: #4b535b;
}
input:not([type="checkbox"]):not([type="radio"]), select, textarea {
  color: #252a30 !important;
  background: #ffffff !important;
  border: 1px solid #d8d5ce !important;
  border-radius: 6px !important;
  box-shadow: none !important;
}
input:focus, select:focus, textarea:focus {
  border-color: #287c79 !important;
  outline: 2px solid rgba(40, 124, 121, 0.18) !important;
  outline-offset: 1px;
  box-shadow: none !important;
}
button, input[type="submit"], #kc-login, .primary-button {
  color: #ffffff !important;
  background: #287c79 !important;
  border: 1px solid #287c79 !important;
  border-radius: 6px !important;
  box-shadow: none !important;
  transform: none !important;
}
button:hover, input[type="submit"]:hover, #kc-login:hover, .primary-button:hover {
  background: #216764 !important;
  border-color: #216764 !important;
}
a, .link a, .footer a {
  color: #287c79 !important;
}
a:hover, .link a:hover, .footer a:hover, a:focus-visible {
  color: #1b5553 !important;
  background: #cfe9e5 !important;
  border-radius: 4px;
  outline-color: #287c79 !important;
}
.active, .selected, [aria-current="page"] {
  color: #1b5553 !important;
  background: #cfe9e5 !important;
}
.developer-badge, .user-badge, .portal-badge {
  color: #287c79 !important;
  background: #eeede8 !important;
  border-color: #e2e0da !important;
  box-shadow: none !important;
}
.error-box, .alert-error, .kc-feedback-text, .form-error {
  color: #b4232d !important;
  background: #fbe9e9 !important;
  border-color: #efcaca !important;
  box-shadow: none !important;
}
@media (max-width: 560px) {
  .card, .container { width: 100% !important; max-width: 100% !important; }
}
    </style>
</head>
<body>
    <div class="container">
        <#nested "form">
    </div>
</body>
</html>
</#macro>
