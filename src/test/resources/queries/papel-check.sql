select p.TIPO_PAPEL ,
       p.STATUS
from PAPEL p
where p.NOME = ':nome'