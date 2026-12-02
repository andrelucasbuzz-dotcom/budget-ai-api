# API Inteligente de Orcamento Financeiro - Spring Boot & Spring AI

Projeto desenvolvido para demonstrar a integracao de Inteligencia Artificial Generativa a uma aplicacao Java com Spring Boot e Spring AI, permitindo interpretar comandos de texto e voz, acionar funcoes reais do sistema via Tool Calling, sintetizar respostas em audio e persistir transacoes financeiras.

## Arquitetura e Recursos Implementados

- **ChatClient e Contexto:** Configuracao de `ChatClient` com memoria de conversacao (`InMemoryChatMemory`) para manter fluencia e contexto entre mensagens.
- **Tool Calling (Function Calling):** Integracao de funcoes reais da aplicacao (`BudgetTools`) acionadas automaticamente pelo LLM para registrar receitas, registrar despesas e consultar o resumo financeiro.
- **Transcription API (Speech-to-Text):** Transcricao de comandos de voz enviados via `MultipartFile` utilizando `OpenAiAudioTranscriptionModel`.
- **Speech API (Text-to-Speech):** Sintese de voz das respostas geradas pelo assistente financeiro utilizando `OpenAiAudioSpeechModel`.
- **Persistencia e Infraestrutura:** Banco de dados PostgreSQL configurado via Docker (`docker-compose.yml`) com Spring Data JPA.
- **Exposicao REST:** Endpoints documentados com Swagger/OpenAPI no `TransactionController`.

## Como Executar

1. **Subir o banco de dados com Docker:**
   ```bash
   docker-compose up -d
   ```

2. **Configurar a chave de API da OpenAI:**
   ```bash
   export OPENAI_API_KEY=sua_chave_aqui
   ```

3. **Executar a aplicacao:**
   ```bash
   mvn spring-boot:run
   ```

4. **Acessar o Swagger UI:**
   ```text
   http://localhost:8080/swagger-ui.html
   ```

## Principais Endpoints (`TransactionController`)

- `GET /api/transactions` - Lista todas as transacoes registradas e exibe o saldo atual.
- `POST /api/transactions` - Cria uma transacao manualmente via JSON.
- `POST /api/transactions/chat` - Envia um comando em linguagem natural (ex: *"Registre uma despesa de 45 reais com almoco"*).
- `POST /api/transactions/audio` - Envia um arquivo de audio com comando de voz, transcreve, executa a operacao financeira e retorna a resposta em texto ou audio MP3.
