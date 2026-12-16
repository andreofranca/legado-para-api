set serveroutput on
declare
  v_id number; v_total number;
  procedure assert(p_cond boolean, p_msg varchar2) is
  begin
    if not p_cond then raise_application_error(-20999,'FALHOU: '||p_msg); end if;
    dbms_output.put_line('OK: '||p_msg);
  end;
begin
  begin
    pedido_pkg.validar_desconto(20,'N');
    assert(false,'desconto 20 sem aprovacao deveria falhar');
  exception when pedido_pkg.e_regra then
    dbms_output.put_line('OK: desconto acima do limite recusado');
  end;

  insert into pedido (cliente, desconto_pct) values ('Cliente Exemplo', 10)
  returning id into v_id;
  insert into pedido_item (pedido_id, descricao, quantidade, preco_unitario)
  values (v_id, 'Item exemplo', 2, 50);
  pedido_pkg.confirmar(v_id);
  select total into v_total from pedido where id = v_id;
  assert(v_total = 90, 'total com 10% de desconto = 90');
  rollback;
  dbms_output.put_line('TODOS OS TESTES PASSARAM');
end;
/
