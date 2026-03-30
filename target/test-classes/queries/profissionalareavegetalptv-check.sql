select pav.HABILITADO_EMISSAO_PTV,
       pav.EXTENSAO_HABILITACAO_PTV
from PROFISSIONAL_AREA_VEGETAL pav
     join PROFISSIONAL p on pav.ID = p.ID
     join PESSOA_FISICA pf on p.PESSOA_FISICA_ID = pf.ID
     join USUARIO u on pf.USUARIO_ID = u.ID
where u.CPF = ':cpf'