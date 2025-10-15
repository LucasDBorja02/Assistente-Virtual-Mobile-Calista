# 📖 Documentação de Intents — Calista

Este documento descreve como a IA deve responder em **JSON** para diferentes comandos do usuário, e quais parâmetros são esperados pelo `CommandManager`.

---

## 1️⃣ Agenda

### Exemplos (mensagem → JSON esperado)

| Mensagem do usuário | JSON esperado |
|---------------------|---------------|
| "Criar evento reunião amanhã às 15h" | `{ "intent": "criar_evento", "params": { "titulo": "Reunião", "descricao": "", "data": "2025-09-17", "hora": "15:00", "urgencia": "NORMAL" } }` |
| "Criar evento prova de cálculo 2 no dia 2025-09-20 às 10:30 urgente" | `{ "intent": "criar_evento", "params": { "titulo": "Prova de cálculo 2", "descricao": "", "data": "2025-09-20", "hora": "10:30", "urgencia": "URGENTE" } }` |
| "Editar evento reunião para começar às 16h" | `{ "intent": "editar_evento", "params": { "id": "3", "titulo": "Reunião", "hora": "16:00" } }` |
| "Remover o evento prova de cálculo 2" | `{ "intent": "remover_evento", "params": { "id": "3" } }` |

### Mapa de parâmetros

- **criar_evento**
    - `titulo` (String) — obrigatório
    - `descricao` (String?) — opcional
    - `data` (String `yyyy-MM-dd`) — obrigatório
    - `hora` (String? `HH:mm`) — opcional
    - `urgencia` (String: `"NORMAL"`, `"URGENTE"`, `"MUITO_URGENTE"`) — opcional

- **editar_evento**
    - `id` (Int) — obrigatório
    - Outros campos iguais a `criar_evento`

- **remover_evento**
    - `id` (Int) — obrigatório

---

## 2️⃣ Notas

### Exemplos

| Mensagem do usuário | JSON esperado |
|---------------------|---------------|
| "Criar nota lista de compras: pão, leite, café" | `{ "intent": "criar_nota", "params": { "titulo": "Lista de compras", "conteudo": "pão, leite, café" } }` |
| "Editar a nota lista de compras e adicionar manteiga" | `{ "intent": "editar_nota", "params": { "id": "5", "titulo": "Lista de compras", "conteudo": "pão, leite, café, manteiga" } }` |
| "Excluir a nota lista de compras" | `{ "intent": "remover_nota", "params": { "id": "5" } }` |

### Mapa de parâmetros

- **criar_nota**
    - `titulo` (String) — obrigatório
    - `conteudo` (String?) — opcional

- **editar_nota**
    - `id` (Int) — obrigatório
    - `titulo` (String) — opcional
    - `conteudo` (String?) — opcional

- **remover_nota**
    - `id` (Int) — obrigatório

---

## 3️⃣ Finanças

### Exemplos

| Mensagem do usuário | JSON esperado |
|---------------------|---------------|
| "Registrar entrada de 2000 reais do salário" | `{ "intent": "registrar_entrada", "params": { "descricao": "Salário", "valor": "2000.0", "categoria": "Salário" } }` |
| "Registrar saída de 50 reais no mercado" | `{ "intent": "registrar_saida", "params": { "descricao": "Compra no mercado", "valor": "50.0", "categoria": "Mercado" } }` |

### Mapa de parâmetros

- **registrar_entrada**
    - `descricao` (String) — obrigatório
    - `valor` (Double) — obrigatório
    - `categoria` (String) — opcional (padrão `"Outros"`)

- **registrar_saida**
    - `descricao` (String) — obrigatório
    - `valor` (Double) — obrigatório
    - `categoria` (String) — opcional (padrão `"Outros"`)

---

## 4️⃣ Investimentos

### Exemplos

| Mensagem do usuário | JSON esperado |
|---------------------|---------------|
| "Investir 1000 reais em Tesouro Selic com resgate em 2026-09-16 e lucro previsto de 120" | `{ "intent": "registrar_investimento", "params": { "titulo": "Tesouro Selic", "valor": "1000.0", "dataAplicacao": "2025-09-16", "dataLucro": "2026-09-16", "lucroPrevisto": "120.0" } }` |
| "Finalizar o investimento de id 4 com resgate hoje" | `{ "intent": "finalizar_investimento", "params": { "id": "4", "dataLucro": "2025-09-16" } }` |

### Mapa de parâmetros

- **registrar_investimento**
    - `titulo` (String) — obrigatório
    - `valor` (Double) — obrigatório
    - `dataAplicacao` (String `yyyy-MM-dd`) — obrigatório
    - `dataLucro` (String `yyyy-MM-dd`?) — opcional
    - `lucroPrevisto` (Double?) — opcional

- **finalizar_investimento**
    - `id` (Int) — obrigatório
    - `dataLucro` (String `yyyy-MM-dd`) — obrigatório (se não informado → usa hoje)

---

# 🎯 Benefícios

- Ajuda a **testar manualmente** o chat.
- Facilita **treinar a IA** com few-shots (ela aprende o formato).
- Funciona como um **contrato técnico** entre IA ↔ app.
- Evita erros de parâmetros faltando ou em formato incorreto.
- Útil se você ou outra pessoa forem **manter o código no futuro**.

---
