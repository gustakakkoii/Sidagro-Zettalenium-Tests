select u.NOME,
       u.CPF
from PESSOA_EXPLORACAO_PECUARIA pep
     join PESSOA p on p.ID = pep.PESSOA_ID
     join PESSOA_FISICA pf on pf.ID = p.ID
     join USUARIO u on u.ID = pf.USUARIO_ID
where u.CPF = ':cpf';
