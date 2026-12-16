# Mapa: trigger Forms → destino na modernização

Módulo fictício "Pedidos" (`PEDIDOS.fmb`), representativo do legado Oracle que mantenho há 18 anos.

| Onde vivia | Regra | Destino |
|---|---|---|
| `WHEN-VALIDATE-ITEM` (desconto) | Desconto máximo de 15% sem aprovação | `pedido_pkg.validar_desconto` |
| `KEY-COMMIT` | Total = soma dos itens − desconto, gravado no cabeçalho | `pedido_pkg.recalcular_total` |
| `POST-QUERY` | Pedido faturado não edita | `pedido_pkg.assert_editavel` + status no modelo |
| `WHEN-BUTTON-PRESSED` (confirmar) | Confirmar exige item e cliente ativo | `pedido_pkg.confirmar` |
| LOV / validação visual | Formato, obrigatoriedade de tela | Fica na apresentação (Forms/APEX/API DTO) |

## Regra de bolso

Se a regra precisa valer para **mais de um canal**, ela desce para a package. Se é só experiência de tela, fica na tela. A API não reimplementa: chama a mesma package ou lê as mesmas tabelas com a mesma semântica.

## Ordem segura de migração

1. Package criada e testada, Forms ainda no ar chamando a package.
2. API publicada em leitura (GET), comparando resultado com a tela.
3. API em escrita para um fluxo piloto, com a tela como fallback.
4. Tela antiga aposenta quando o canal novo prova paridade — nunca antes.
