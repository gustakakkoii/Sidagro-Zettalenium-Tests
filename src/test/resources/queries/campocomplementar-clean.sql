-- 1. Excluir as associações do grupo desejado
delete
from CAMPO_COMPLEMENTAR_ESPECIE cce using ESPECIE e
where cce.ESPECIE_ID = e.ID
  and e.CODIGOMAPA = ':id';

-- 2. Excluir valores possíveis relacionados a campos que ficaram órfãos
delete
from VALOR_POSSIVEL_CAMPO_COMPLEMENTAR vpcc using CAMPO_COMPLEMENTAR cc
    left join CAMPO_COMPLEMENTAR_ESPECIE cce on cce.CAMPO_COMPLEMENTAR_ID = cc.ID
where vpcc.CAMPO_COMPLEMENTAR_ID = cc.ID
  and cce.CAMPO_COMPLEMENTAR_ID is null;

-- 3. Excluir campos complementares que ficaram "órfãos"
delete
from CAMPO_COMPLEMENTAR
where ID not in (select CAMPO_COMPLEMENTAR_ID
                 from CAMPO_COMPLEMENTAR_ESPECIE
                 where CAMPO_COMPLEMENTAR_ID is not null);

-- 4. Exclui a espécie
delete
from ESPECIE
where CODIGOMAPA = ':id';