# Bem-estar nas Relações (ProjetoPDM)

Aplicação Android de apoio a vítimas de violência doméstica, desenvolvida no mini-projeto coletivo de **Programação de Dispositivos Móveis** (Universidade da Beira Interior, 2026/2027).

**Grupo n.º [X]**

| Elemento | Número | Parte principal |
|---|---|---|
| Francisco Nogueira | 54157 | Definições (contactos, mensagem de ajuda, morada de referência) |
| Diogo Nogueira | 53951 | SOS (envio de SMS com localização, reenvio) |
| Beatriz Caldeirinha | 51914 | Quiz, jogos, ajuda, plano de segurança, design e integração |

Docente: Paulo Fazendeiro

📄 **Relatório:** [docs/Relatorio_PDM.pdf](docs/Relatorio_PDM.pdf)

## O que a aplicação faz

- **Está tudo bem?** – questionário de autoavaliação (as respostas não são guardadas).
- **Aprender** – tipos de violência e os jogos "Mito ou Facto?" e "Como ajudarias?".
- **Mensagem rápida (SOS)** – envia por SMS um pedido de ajuda, com a localização, aos contactos de confiança. Também abre ao manter premido o ícone da app.
- **Onde pedir ajuda** – 112, linhas de apoio e plano de segurança.
- **Definições** – contactos de confiança, mensagem de ajuda e morada de referência.
- Botão **Sair rápido** em todos os ecrãs, exceto no SOS.

## Requisitos

- Android Studio (versão recente, com suporte para AGP 9.3)
- JDK 25 (o Gradle usa a toolchain 25; o Android Studio trata disto)
- Android SDK com a **API 37** instalada (compileSdk / targetSdk 37)
- Dispositivo ou emulador com **Android 10 (API 29) ou superior**
- Para testar o envio de SMS: um telemóvel real com cartão SIM

### Versões principais

| Componente | Versão |
|---|---|
| Gradle (wrapper) | 9.5.0 |
| Android Gradle Plugin | 9.3.3 |
| KSP | 2.3.6 |
| Room | 2.8.5 |
| Material Components | 1.14.0 |
| AppCompat | 1.8.0 |
| Play Services Location | 21.3.0 |
| JUnit | 4.13.2 |

A lista completa está em `gradle/libs.versions.toml`. As dependências são descarregadas automaticamente pelo Gradle.

## Estrutura do projeto

```
app/    Módulo da aplicação: Definições, base de dados Room e SOS (MVVM)
quiz/   Módulo biblioteca: ecrã inicial, questionário, jogos, ajuda, plano de segurança
docs/   Relatório
```

O ecrã inicial (`InicioActivity`) está no módulo `quiz`; os dois módulos geram uma única app.

## Instalação e execução

1. Clonar o repositório:
   ```
   git clone https://github.com/franciscojsonogueira-sketch/ProjetoPDM.git
   ```
2. Abrir a pasta no Android Studio (**File → Open**) e esperar que termine o *Gradle sync*.
3. Escolher um emulador ou um telemóvel ligado por USB (com depuração USB ativa).
4. Carregar em **Run** (configuração `app`).

## Configuração para testar o SOS (dados de exemplo)

A app não usa servidores nem dados externos; tudo fica guardado no telemóvel. Para experimentar o SOS:

1. Abrir as **Definições** (ícone da engrenagem no ecrã inicial).
2. Em **Contactos**, adicionar 1 ou 2 contactos de teste (números de telemóvel portugueses, 9 dígitos começados por 91, 92, 93 ou 96) e aceitar a autorização de SMS.
3. Em **Mensagem de ajuda**, escrever uma mensagem (por exemplo, "Esqueci-me das chaves, passa cá").
4. Em **Local de referência**, escrever uma morada (usada quando não há localização) e aceitar a autorização de localização.
5. No ecrã inicial, tocar em **Mensagem rápida** e deslizar para a direita.

> ⚠️ O SMS é enviado a sério. Usar apenas números de pessoas que saibam que vão receber uma mensagem de teste. No emulador não é possível confirmar o envio real.

Autorizações pedidas: `SEND_SMS`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` e `ACCESS_NETWORK_STATE`.

## Testes

Testes unitários (JUnit) do módulo `quiz`:

- `AvaliacaoTest` – cálculo do resultado do questionário e estrutura dos jogos
- `PlanoSegurancaTest` – conteúdo do plano de segurança

Para correr:

- No Android Studio: botão direito em `quiz/src/test` → **Run Tests**
- Ou no terminal (Windows): `gradlew.bat :quiz:testDebugUnitTest`  
  (Linux/macOS: `./gradlew :quiz:testDebugUnitTest`)

Os restantes fluxos foram testados manualmente (ver secção 6 do relatório).

## Credenciais e dados confidenciais

O projeto não precisa de chaves de API, palavras-passe nem contas. O ficheiro `local.properties` (caminho do SDK, gerado pelo Android Studio) está no `.gitignore` e não é enviado.
