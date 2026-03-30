select u.NOME,
       u.CPF,
       pso.SERVICO_OFICIAL,
       pso.MASP,
       ua.NOME as UNIDADE_ADMINISTRATIVA,
       pso.STATUS
from PROFISSIONAL_SERVICO_OFICIAL pso
         join PESSOA_FISICA pf on pso.PESSOA_FISICA_ID = pf.ID
         join USUARIO u on pf.USUARIO_ID = u.ID
         left join UNIDADE_ADMINISTRATIVA ua on ua.ID = pso.UNIDADE_ADMINISTRATIVA_ID
where u.CPF = ':cpf';
