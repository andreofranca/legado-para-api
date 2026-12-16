-- Regras que viviam em triggers do Forms, agora em um unico contrato.
create or replace package pedido_pkg as
  e_regra exception;
  pragma exception_init(e_regra, -20010);
  procedure validar_desconto(p_pct in number, p_aprovado in varchar2 default 'N');
  procedure assert_editavel(p_pedido_id in number);
  procedure recalcular_total(p_pedido_id in number);
  procedure confirmar(p_pedido_id in number);
end pedido_pkg;
/

create or replace package body pedido_pkg as
  procedure validar_desconto(p_pct in number, p_aprovado in varchar2 default 'N') is
  begin
    if p_pct > 15 and nvl(p_aprovado,'N') <> 'S' then
      raise_application_error(-20010, 'Desconto acima de 15% exige aprovacao.');
    end if;
  end;

  procedure assert_editavel(p_pedido_id in number) is
    v_status pedido.status%type;
  begin
    select status into v_status from pedido where id = p_pedido_id;
    if v_status in ('FATURADO','CANCELADO') then
      raise_application_error(-20010, 'Pedido ' || lower(v_status) || ' nao pode ser editado.');
    end if;
  exception when no_data_found then
    raise_application_error(-20010, 'Pedido inexistente: ' || p_pedido_id);
  end;

  procedure recalcular_total(p_pedido_id in number) is
  begin
    update pedido p
       set total = round(
             (select nvl(sum(i.quantidade * i.preco_unitario),0)
                from pedido_item i where i.pedido_id = p.id)
             * (1 - p.desconto_pct/100), 2)
     where p.id = p_pedido_id;
  end;

  procedure confirmar(p_pedido_id in number) is
    v_itens number;
  begin
    assert_editavel(p_pedido_id);
    select count(*) into v_itens from pedido_item where pedido_id = p_pedido_id;
    if v_itens = 0 then
      raise_application_error(-20010, 'Pedido sem itens nao pode ser confirmado.');
    end if;
    recalcular_total(p_pedido_id);
    update pedido set status = 'CONFIRMADO' where id = p_pedido_id;
  end;
end pedido_pkg;
/
