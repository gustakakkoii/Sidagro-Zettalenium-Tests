select pav.CREA,
       fp.LABEL,
       u.NOME,
       p.STATUS
from PROFISSIONAL_AREA_VEGETAL pav
    join PROFISSIONAL p on p.ID = pav.ID
    join FORMACAO_PROFISSIONAL fp on fp.ID = p.FORMACAO_PROFISSIONAL_ID
    join PESSOA_FISICA pf on P.PESSOA_FISICA_ID = PF.ID
    join USUARIO u on u.ID = pf.USUARIO_ID
where u.CPF = ':cpf'