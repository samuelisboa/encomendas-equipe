#!/bin/bash
U=http://localhost:8080

if ! curl -s -o /dev/null "$U/clientes"; then
  echo "A aplicação não está rodando. Inicie EncomendasApplication primeiro."
  exit 1
fi

DATA=$(date -v+20d +%F)
RESP=$(mktemp)

chamar() {
  echo
  echo "=================================================="
  echo "$1"
  echo "$2 $3"
  read -r -p "[Enter para executar] "
  CODIGO=$(curl -s -o "$RESP" -w '%{http_code}' -X "$2" "$U$3" -H 'Content-Type: application/json' ${4:+-d "$4"})
  echo "HTTP $CODIGO"
  python3 -m json.tool --no-ensure-ascii "$RESP" 2>/dev/null || cat "$RESP"
}

id_de() {
  python3 -c 'import json,sys; d=json.load(open(sys.argv[1])); print(d["materiais"][-1]["id"] if sys.argv[2]=="material" else d["id"])' "$RESP" "$1"
}

chamar "1. Cadastrar cliente" POST /clientes "{\"nome\":\"Ana Souza\",\"telefone\":\"83$(date +%H%M%S)\"}"
CLIENTE=$(id_de registro)

chamar "2. Registrar o pedido" POST /pedidos "{\"clienteId\":$CLIENTE,\"descricao\":\"Lembrancinhas de casamento\",\"personalizacao\":\"Iniciais A e B\",\"quantidade\":50,\"dataEntrega\":\"$DATA\",\"valorTotal\":450}"
P=/pedidos/$(id_de registro)

chamar "3. Confirmar sem sinal (deve BLOQUEAR)" PATCH $P/confirmar
chamar "4. Receber o sinal" POST $P/pagamentos '{"valor":150,"forma":"PIX"}'
chamar "5. Confirmar o pedido" PATCH $P/confirmar
chamar "6. Informar o material necessário" POST $P/materiais '{"nome":"Papel perolado","quantidade":"50 folhas"}'
MATERIAL=$(id_de material)
chamar "7. Lista de compras" GET /compras-pendentes
chamar "8. Produzir sem material (deve BLOQUEAR)" PATCH $P/iniciar-producao
chamar "9. Material chegou" PATCH $P/materiais/$MATERIAL/disponivel
chamar "10. Iniciar a produção" PATCH $P/iniciar-producao
chamar "11. Cliente pede uma mudança" PUT $P "{\"personalizacao\":\"Iniciais em dourado\",\"quantidade\":60,\"dataEntrega\":\"$DATA\",\"valorTotal\":520}"
chamar "12. Concluir sem ver a mudança (deve BLOQUEAR)" PATCH $P/concluir
chamar "13. Produção confirma que viu a mudança" PATCH $P/ciencia-alteracao
chamar "14. Concluir a produção" PATCH $P/concluir
chamar "15. Entregar com saldo em aberto (deve BLOQUEAR)" PATCH $P/entregar
chamar "16. Receber o saldo" POST $P/pagamentos '{"valor":370,"forma":"DINHEIRO"}'
chamar "17. Entregar" PATCH $P/entregar

rm -f "$RESP"
echo
echo "Demonstração concluída."
