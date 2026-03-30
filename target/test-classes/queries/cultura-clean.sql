-- 1. Deleta registros da tabela 'cultura_praga'
delete
from CULTURA_PRAGA cp using CULTURA c
where cp.CULTURA_ID = c.ID
  and c.NOME = ':id';


-- 2. Deleta registros da tabela 'variedade_cultura'
delete
from VARIEDADE_CULTURA vc using CULTURA c
where vc.CULTURA_ID = c.ID
  and c.NOME = ':id';


-- 3. Deleta o registro principal da tabela 'cultura'
delete
from CULTURA c
where c.NOME = ':id';