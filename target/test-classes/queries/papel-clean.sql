delete
from PAPEL p
where p.NOME = ':id';

delete
from PAPEL_PERMISSAO pp using PAPEL p
where pp.PAPEL_ID = p.ID
  and p.NOME = ':id';