-- 1. Remove os Anexos do Profissional (Filho do Profissional)
delete
from ANEXO_PROFISSIONAL
where PROFISSIONAL_ID in (select p.ID
                          from PROFISSIONAL p
                               join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                               join USUARIO u on pf.USUARIO_ID = u.ID
                          where u.CPF = ':id');

--2. Remove o vínculo do Profissional com as Pragas
delete
from PROFISSIONAL_AREA_VEGETAL_PRAGA
where PROFISSIONAL_AREA_VEGETAL_PRAGA.PROFISSIONAL_AREA_VEGETAL_ID in (select p.ID
                                                                       from PROFISSIONAL p
                                                                            join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                                                                            join USUARIO u on pf.USUARIO_ID = u.ID
                                                                       where u.CPF = ':id');

-- 3. Remove o Profissional Area Vegetal
delete
from PROFISSIONAL_AREA_VEGETAL
where ID in (select p.ID
             from PROFISSIONAL p
                  join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                  join USUARIO u on pf.USUARIO_ID = u.ID
             where u.CPF = ':id');

-- 4. Remove o Profissional (Pai)
delete
from PROFISSIONAL
where ID in (select p.ID
             from PROFISSIONAL p
                  join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
                  join USUARIO u on pf.USUARIO_ID = u.ID
             where u.CPF = ':id');