select u.NOME,
       u.CPF
from PESSOA_ESTABELECIMENTO_AGROPECUARIO pea
     join PESSOA p on p.ID = pea.PESSOA_ID
     join PESSOA_FISICA pf on pf.ID = p.ID
     join USUARIO u on u.ID = pf.USUARIO_ID
where u.CPF = ':cpf';