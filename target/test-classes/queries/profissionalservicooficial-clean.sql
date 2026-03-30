-- 1. Remove os Anexos vinculados ao Profissional de Serviço Oficial
delete
from ANEXO_PROFISSIONAL_SERVICO_OFICIAL apso
where apso.PROFISSIONAL_SERVICO_OFICIAL_ID in (select pso.ID
                                          from PROFISSIONAL_SERVICO_OFICIAL pso
                                                   inner join PESSOA_FISICA pf on pso.PESSOA_FISICA_ID = pf.ID
                                                   inner join USUARIO u on pf.USUARIO_ID = u.ID
                                          where u.CPF = ':id');

-- 2. Remove o Profissional de Serviço Oficial
delete
from PROFISSIONAL_SERVICO_OFICIAL
where ID in (select pso.ID
             from PROFISSIONAL_SERVICO_OFICIAL pso
                      inner join PESSOA_FISICA pf on pso.PESSOA_FISICA_ID = pf.ID
                      inner join USUARIO u on pf.USUARIO_ID = u.ID
             where u.CPF = ':id');