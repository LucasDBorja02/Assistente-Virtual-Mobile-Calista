Usuário: "Criar evento reunião amanhã às 15h"
{
"intent": "criar_evento",
"params": {
"titulo": "Reunião",
"descricao": "",
"data": "2025-09-17",
"hora": "15:00",
"urgencia": "NORMAL"
}
}

Usuário: "Criar evento prova de cálculo 2 no dia 2025-09-20 às 10:30 urgente"
{
"intent": "criar_evento",
"params": {
"titulo": "Prova de cálculo 2",
"descricao": "",
"data": "2025-09-20",
"hora": "10:30",
"urgencia": "URGENTE"
}
}

Usuário: "Editar evento reunião para começar às 16h"
{
"intent": "editar_evento",
"params": {
"id": "3",
"titulo": "Reunião",
"hora": "16:00"
}
}

Usuário: "Remover o evento prova de cálculo 2"
{
"intent": "remover_evento",
"params": {
"id": "3"
}
}

Usuário: "Criar nota lista de compras: pão, leite, café"
{
"intent": "criar_nota",
"params": {
"titulo": "Lista de compras",
"conteudo": "pão, leite, café"
}
}

Usuário: "Editar a nota lista de compras e adicionar manteiga"
{
"intent": "editar_nota",
"params": {
"id": "5",
"titulo": "Lista de compras",
"conteudo": "pão, leite, café, manteiga"
}
}

Usuário: "Excluir a nota lista de compras"
{
"intent": "remover_nota",
"params": {
"id": "5"
}
}

Usuário: "Registrar entrada de 2000 reais do salário"
{
"intent": "registrar_entrada",
"params": {
"descricao": "Salário",
"valor": "2000.0",
"categoria": "Salário"
}
}

Usuário: "Registrar saída de 50 reais no mercado"
{
"intent": "registrar_saida",
"params": {
"descricao": "Compra no mercado",
"valor": "50.0",
"categoria": "Mercado"
}
}

Usuário: "Investir 1000 reais em Tesouro Selic com resgate em 2026-09-16 e lucro previsto de 120"
{
"intent": "registrar_investimento",
"params": {
"titulo": "Tesouro Selic",
"valor": "1000.0",
"dataAplicacao": "2025-09-16",
"dataLucro": "2026-09-16",
"lucroPrevisto": "120.0"
}
}

Usuário: "Finalizar o investimento de id 4 com resgate hoje"
{
"intent": "finalizar_investimento",
"params": {
"id": "4",
"dataLucro": "2025-09-16"
}
}

Usuário: "Qual é a capital da França?"
{ "intent": null, "params": {} }
