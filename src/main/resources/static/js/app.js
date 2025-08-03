document.addEventListener('DOMContentLoaded', function() {
    initTheme();
    initPasswordGenerator();
    initPasswordForm();
    initPasswordsList();
    initPasswordToggle();
    initSearch();
});

function initTheme() {
    const themeToggle = document.getElementById('themeToggle');
    const currentTheme = localStorage.getItem('theme') || 'light';

    document.documentElement.setAttribute('data-theme', currentTheme);
    if (currentTheme === 'dark') {
        document.body.classList.add('dark');
        themeToggle.textContent = '☀️';
    }

    themeToggle.addEventListener('click', function() {
        const theme = document.documentElement.getAttribute('data-theme');
        const newTheme = theme === 'dark' ? 'light' : 'dark';

        document.documentElement.setAttribute('data-theme', newTheme);
        document.body.classList.toggle('dark');
        localStorage.setItem('theme', newTheme);
        themeToggle.textContent = newTheme === 'dark' ? '☀️' : '🌙';
    });
}

function initPasswordGenerator() {
    const generateBtn = document.getElementById('generatePassword');
    const regenerateBtn = document.getElementById('regeneratePassword');
    const passwordInput = document.getElementById('password');
    const passwordOptions = document.getElementById('passwordOptions');

    generateBtn.addEventListener('click', function() {
        passwordOptions.style.display = passwordOptions.style.display === 'none' ? 'block' : 'none';
        if (passwordOptions.style.display === 'block') {
            generateNewPassword();
        }
    });

    regenerateBtn.addEventListener('click', generateNewPassword);

    function generateNewPassword() {
        const length = document.getElementById('passwordLength').value;
        const includeUppercase = document.getElementById('includeUppercase').checked;
        const includeLowercase = document.getElementById('includeLowercase').checked;
        const includeNumbers = document.getElementById('includeNumbers').checked;
        const includeSymbols = document.getElementById('includeSymbols').checked;

        fetch('/api/generate-password', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                length: parseInt(length),
                includeUppercase,
                includeLowercase,
                includeNumbers,
                includeSymbols
            })
        })
            .then(response => response.json())
            .then(data => {
                passwordInput.value = data.password;
            })
            .catch(error => {
                console.error('Erro ao gerar senha:', error);
                passwordInput.value = generatePasswordLocal(length, includeUppercase, includeLowercase, includeNumbers, includeSymbols);
            });
    }
}

function generatePasswordLocal(length, upper, lower, numbers, symbols) {
    const upperChars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
    const lowerChars = 'abcdefghijklmnopqrstuvwxyz';
    const numberChars = '0123456789';
    const symbolChars = '!@#$%^&*()_+-=[]{}|;:,.<>?';

    let charset = '';
    let password = '';

    if (upper) charset += upperChars;
    if (lower) charset += lowerChars;
    if (numbers) charset += numberChars;
    if (symbols) charset += symbolChars;

    if (!charset) charset = lowerChars;

    for (let i = 0; i < length; i++) {
        password += charset.charAt(Math.floor(Math.random() * charset.length));
    }

    return password;
}

function initPasswordForm() {
    const form = document.getElementById('passwordForm');

    form.addEventListener('submit', function(e) {
        e.preventDefault();

        const formData = {
            siteName: document.getElementById('siteName').value,
            siteUrl: document.getElementById('siteUrl').value,
            email: document.getElementById('email').value,
            username: document.getElementById('username').value,
            password: document.getElementById('password').value
        };

        fetch('/api/passwords', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(formData)
        })
            .then(response => {
                if (response.ok) {
                    form.reset();
                    document.getElementById('passwordOptions').style.display = 'none';
                    loadPasswords();
                    showNotification('Senha salva com sucesso!', 'success');
                } else {
                    throw new Error('Erro ao salvar senha');
                }
            })
            .catch(error => {
                console.error('Erro:', error);
                showNotification('Erro ao salvar senha', 'error');
            });
    });
}

function initPasswordsList() {
    loadPasswords();
}

function loadPasswords() {
    fetch('/api/passwords')
        .then(response => response.json())
        .then(passwords => {
            displayPasswords(passwords);
        })
        .catch(error => {
            console.error('Erro ao carregar senhas:', error);
            document.getElementById('passwordsList').innerHTML =
                '<div class="alert alert-danger">Erro ao carregar senhas</div>';
        });
}

function displayPasswords(passwords) {
    const container = document.getElementById('passwordsList');
    if (!container) return;

    if (passwords.length === 0) {
        container.innerHTML = '<p class="text-muted text-center">Nenhuma senha salva ainda. Adicione sua primeira senha!</p>';
        return;
    }

    const html = passwords.map(password => `
        <div class="card mb-3 password-item" data-site="${password.siteName.toLowerCase()}">
            <div class="card-body">
                <div class="row align-items-center">
                    <div class="col-md-2">
                        <strong>🌐 ${password.siteName}</strong>
                        ${password.siteUrl ? `<br><small class="text-muted">${password.siteUrl}</small>` : ''}
                    </div>
                    
                    <div class="col-md-3 email-column">
                        <small class="text-muted">📧 Email:</small><br>
                        <span class="email-text">${password.email}</span>
                    </div>
                    
                    <div class="col-md-2 username-column">
                        <small class="text-muted">👤 Usuário:</small><br>
                        <span class="username-text">${password.username}</span>
                    </div>
                    
                    <div class="col-md-3 offset-md-1 password-column">
                        <small class="text-muted">🔐 Senha:</small><br>
                        <div class="input-group input-group-sm">
                            <input type="password" class="form-control password-field" value="${password.password}" readonly>
                            <button class="btn btn-outline-secondary toggle-password-btn" type="button">👁️</button>
                            <button class="btn btn-outline-primary copy-password-btn" type="button" data-password="${password.password}">📋</button>
                        </div>
                    </div>
                    
                    <div class="col-md-1 text-end actions-column">
                        <button class="btn btn-sm btn-outline-danger delete-btn" data-id="${password.id}" title="Excluir">
                            🗑️
                        </button>
                    </div>
                </div>
            </div>
        </div>
    `).join('');

    container.innerHTML = html;

    container.querySelectorAll('.toggle-password-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const input = this.previousElementSibling;
            input.type = input.type === 'password' ? 'text' : 'password';
            this.textContent = input.type === 'password' ? '👁️' : '🙈';
        });
    });

    container.querySelectorAll('.copy-password-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            navigator.clipboard.writeText(this.dataset.password).then(() => {
                showNotification('Senha copiada!', 'success');
            });
        });
    });

    container.querySelectorAll('.delete-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            if (confirm('Tem certeza que deseja excluir esta senha?')) {
                deletePassword(this.dataset.id);
            }
        });
    });
}


function deletePassword(id) {
    fetch(`/api/passwords/${id}`, { method: 'DELETE' })
        .then(response => {
            if (response.ok) {
                loadPasswords();
                showNotification('Senha excluída com sucesso!', 'success');
            } else {
                throw new Error('Erro ao excluir senha');
            }
        })
        .catch(error => {
            console.error('Erro:', error);
            showNotification('Erro ao excluir senha', 'error');
        });
}

function initPasswordToggle() {
    const toggleBtn = document.getElementById('togglePassword');
    const passwordInput = document.getElementById('password');

    toggleBtn.addEventListener('click', function() {
        passwordInput.type = passwordInput.type === 'password' ? 'text' : 'password';
        this.textContent = passwordInput.type === 'password' ? '👁️' : '🙈';
    });
}

function initSearch() {
    const searchInput = document.getElementById('searchPasswords');

    searchInput.addEventListener('input', function() {
        const searchTerm = this.value.toLowerCase();
        const passwordItems = document.querySelectorAll('.password-item');

        passwordItems.forEach(item => {
            const siteName = item.dataset.site;
            if (siteName.includes(searchTerm)) {
                item.style.display = 'block';
            } else {
                item.style.display = 'none';
            }
        });
    });
}

function showNotification(message, type) {
    const notification = document.createElement('div');
    notification.className = `alert alert-${type === 'success' ? 'success' : 'danger'} position-fixed`;
    notification.style.top = '20px';
    notification.style.right = '20px';
    notification.style.zIndex = '9999';
    notification.textContent = message;

    document.body.appendChild(notification);

    setTimeout(() => {
        notification.remove();
    }, 3000);
}