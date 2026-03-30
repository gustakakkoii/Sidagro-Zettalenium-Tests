select u.NOME, u.EMAIL, u.STATUS
from USUARIO u
where u.CPF = ':cpf';