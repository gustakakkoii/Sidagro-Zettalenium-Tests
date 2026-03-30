select u.NOME,
       u.CPF,
       paa.NUMERO_REGISTRO_PROFISSIONAL,
       paa.TIPO_REGISTRO_CRMV,
       p.STATUS
from PROFISSIONAL_AREA_ANIMAL paa
         join PROFISSIONAL p on paa.ID = p.ID
         join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
         join USUARIO u on pf.USUARIO_ID = u.ID
where u.CPF = ':cpf';