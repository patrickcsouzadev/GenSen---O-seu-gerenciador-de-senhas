# 🔐 GenSen - Gerenciador de Senhas Seguro

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)](https://spring.io/projects/spring-boot)
[![Bootstrap](https://img.shields.io/badge/Bootstrap-5.x-purple.svg)](https://getbootstrap.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

GenSen é um gerenciador de senhas moderno e seguro, desenvolvido com Spring Boot e frontend responsivo. Oferece criptografia AES, verificação por email, geração de senhas seguras e interface intuitiva com tema escuro/claro.

## 📋 Índice

- [Características](#-características)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Pré-requisitos](#-pré-requisitos)
- [Instalação e Configuração](#-instalação-e-configuração)
- [Como Usar](#-como-usar)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Segurança](#-segurança)
- [API Endpoints](#-api-endpoints)
- [Screenshots](#-screenshots)
- [Contribuição](#-contribuição)
- [Licença](#-licença)
- [Contato](#-contato)

## ✨ Características

### 🔒 Segurança
- **Criptografia AES-256** para armazenamento seguro de senhas
- **Hash BCrypt** para senhas de usuários
- **Verificação por email** obrigatória para ativação de contas
- **Tokens de verificação** com expiração automática (24 horas)

### 🎨 Interface
- **Design responsivo** compatível com dispositivos móveis
- **Tema escuro/claro** com persistência da preferência
- **Interface intuitiva** com ícones e feedback visual
- **Busca em tempo real** nas senhas armazenadas

### 🛠 Funcionalidades
- **Gerador de senhas seguras** com opções personalizáveis
- **Gerenciamento completo** de senhas (CRUD)
- **Visualização/ocultação** de senhas com um clique
- **Cópia rápida** para área de transferência
- **Categorização** por site/aplicação

## 🛠 Tecnologias Utilizadas

### Backend
- **Java 17+** - Linguagem de programação
- **Spring Boot 3.x** - Framework principal
- **Spring Security** - Autenticação e autorização
- **Spring Data JPA** - Persistência de dados
- **Hibernate** - ORM (Object-Relational Mapping)
- **Jakarta Validation** - Validação de dados
- **JavaMail** - Envio de emails de verificação

### Frontend
- **HTML5** - Estrutura das páginas
- **CSS3** - Estilização e responsividade
- **JavaScript (ES6+)** - Interatividade e AJAX
- **Bootstrap 5** - Framework CSS responsivo
- **Thymeleaf** - Template engine para Java

### Banco de Dados
- **H2 Database** (desenvolvimento)
- **MySQL/PostgreSQL** (produção)

### Outras Tecnologias
- **Maven** - Gerenciamento de dependências
- **Webjars** - Gerenciamento de bibliotecas frontend

## 📋 Pré-requisitos

- Java 17 ou superior
- Maven 3.6 ou superior
- Servidor de email SMTP configurado
- Navegador web moderno

## 🚀 Instalação e Configuração

### 1. Clone o repositório
```bash
git clone https://github.com/patrickcsouzadev/GenSen---O-seu-gerenciador-de-senhas.git
cd gensen
```

### 2. Configure o arquivo `application.properties`
```properties
# Configurações do Banco de Dados
spring.datasource.url=jdbc:h2:mem:gensen
spring.datasource.username=sa
spring.datasource.password=
spring.h2.console.enabled=true

# Configurações JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Configurações de Email
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=seu-email@gmail.com
spring.mail.password=sua-senha-app
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Configurações da Aplicação
app.base-url=http://localhost:8080
app.encryption.key=sua-chave-secreta-16-chars
```

### 3. Compile e execute o projeto
```bash
mvn clean install
mvn spring-boot:run
```

### 4. Acesse a aplicação
Abra seu navegador e acesse: `http://localhost:8080`

## 📖 Como Usar

### 1. Primeiro Registro
1. Acesse `/register` ou clique em "Registre-se"
2. Preencha username, email e senha
3. Clique em "Registrar"
4. Verifique seu email (incluindo pasta de spam)
5. Clique no link de verificação

### 2. Login
1. Acesse `/login`
2. Digite suas credenciais
3. Clique em "Entrar"

### 3. Gerenciando Senhas
#### Adicionar Nova Senha
1. No dashboard, preencha o formulário "Adicionar Nova Senha"
2. Use o gerador de senhas para criar senhas seguras
3. Ajuste as opções de geração conforme necessário
4. Clique em "Salvar Senha"

#### Visualizar Senhas
- Clique no ícone 👁️ para mostrar/ocultar senhas
- Use o ícone 📋 para copiar senhas
- Use a barra de busca para filtrar senhas

#### Excluir Senhas
- Clique no ícone 🗑️ ao lado da senha
- Confirme a exclusão no diálogo

### 4. Configurações
- Use o botão 🌙/☀️ para alternar entre tema escuro/claro
- Clique em "Sair" para fazer logout

## 📁 Estrutura do Projeto

```
gensen/
├── src/main/java/com/gensen/
│   ├── config/
│   │   └── SecurityConfig.java          # Configurações de segurança
│   ├── controller/
│   │   ├── AuthController.java          # Controlador de autenticação
│   │   └── PasswordController.java      # Controlador da API de senhas
│   ├── dto/
│   │   ├── LoginDto.java               # DTO para login
│   │   ├── PasswordDto.java            # DTO para senhas
│   │   └── UserRegistrationDto.java    # DTO para registro
│   ├── entity/
│   │   ├── Password.java               # Entidade senha
│   │   ├── User.java                   # Entidade usuário
│   │   └── VerificationToken.java      # Entidade token verificação
│   ├── repository/
│   │   ├── PasswordRepository.java     # Repositório de senhas
│   │   ├── UserRepository.java         # Repositório de usuários
│   │   └── VerificationTokenRepository.java
│   ├── service/
│   │   ├── EmailService.java           # Serviço de email
│   │   ├── PasswordGeneratorService.java
│   │   ├── PasswordService.java        # Serviço de senhas
│   │   └── UserService.java            # Serviço de usuários
│   └── GenSenApplication.java          # Classe principal
├── src/main/resources/
│   ├── static/
│   │   ├── css/style.css              # Estilos personalizados
│   │   └── js/app.js                  # JavaScript principal
│   ├── templates/
│   │   ├── dashboard.html             # Página principal
│   │   ├── login.html                 # Página de login
│   │   ├── register.html              # Página de registro
│   │   ├── verification-success.html  # Sucesso na verificação
│   │   └── verification-error.html    # Erro na verificação
│   └── application.properties         # Configurações da aplicação
└── pom.xml                           # Dependências Maven
```

## 🔐 Segurança

### Criptografia
- **Senhas dos usuários**: Hash BCrypt com salt automático
- **Senhas armazenadas**: Criptografia AES-256 simétrica
- **Tokens de verificação**: UUID únicos com expiração

### Validações
- Validação de email no frontend e backend
- Senhas com mínimo de 6 caracteres
- Username único e obrigatório
- Sanitização de entradas

### Sessões
- Sessões HTTP com timeout automático
- Invalidação de sessão no logout
- Verificação de autenticação em todas as rotas protegidas

## 🌐 API Endpoints

### Autenticação
```http
POST /login              # Login do usuário
POST /register           # Registro de novo usuário
GET  /verify?token=xyz   # Verificação de email
GET  /logout             # Logout
```

### Senhas (API REST)
```http
GET    /api/passwords           # Listar senhas do usuário
POST   /api/passwords           # Salvar nova senha
DELETE /api/passwords/{id}      # Excluir senha
POST   /api/generate-password   # Gerar senha segura
```

### Páginas
```http
GET /                    # Redirecionamento inteligente
GET /dashboard          # Dashboard principal
GET /login              # Página de login
GET /register           # Página de registro
```

## 📱 Screenshots

*Dashboard Principal*
- Interface limpa com lista de senhas
- Gerador de senhas integrado
- Tema escuro/claro

*Página de Login*
- Design minimalista
- Feedback de erros
- Links para registro

*Gerador de Senhas*
- Opções personalizáveis
- Pré-visualização em tempo real
- Controles intuitivos

## 🤝 Contribuição

1. Faça um fork do projeto
2. Crie uma branch para sua feature (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -am 'Adiciona nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

### Diretrizes de Contribuição
- Mantenha o código limpo e bem documentado
- Siga os padrões de nomenclatura existentes
- Teste suas alterações antes de submeter
- Atualize a documentação quando necessário

## 📄 Licença

Este projeto está licenciado sob a Licença MIT - veja o arquivo [LICENSE](LICENSE) para detalhes.

## 📞 Contato

- **Email**: gensen.gerencia@gmail.com
- **Projeto**: GenSen - Gerenciador de Senhas

---

⭐ Se este projeto foi útil para você, considere dar uma estrela no repositório!

**Desenvolvido com ❤️ para manter suas senhas seguras**