select pf.SITUACAO_INDIVIDUO,
       pf.ESTADO_CIVIL,
       pf.SEXO,
       pf.APELIDO
from PESSOA_FISICA pf
    join USUARIO u on u.ID = pf.USUARIO_ID
where u.CPF = ':cpf';
