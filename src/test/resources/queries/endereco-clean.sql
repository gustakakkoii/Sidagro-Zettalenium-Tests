--Exclui pessoa fisica
delete
from PESSOA_FISICA pf using PESSOA p
join ENDERECO e on p.ENDERECO_POSTAL_ID = e.ID
where pf.ID = p.ID
  and p.TIPO_PESSOA = 'PESSOA_FISICA'
  and e.CEP = ':id';

-- Exclui pessoa juridica
delete
from PESSOA_JURIDICA pj using PESSOA p
join ENDERECO e on p.ENDERECO_POSTAL_ID = e.id
where pj.ID = p.ID
  and p.TIPO_PESSOA = 'PESSOA_JURIDICA'
  and e.CEP = ':id';

--Exclui pessoa
delete
from PESSOA p using ENDERECO e
where p.ENDERECO_POSTAL_ID = e.ID
  and e.CEP = ':id';

delete
from ENDERECO em
where em.CEP = ':id'
