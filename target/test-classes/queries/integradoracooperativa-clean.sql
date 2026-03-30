delete
from MEIO_CONTATO_INTEGRADORA_COOPERATIVA mcic
where mcic.INTEGRADORA_COOPERATIVA_ID = (select ID
                                         from INTEGRADORA_COOPERATIVA ic
                                         where ic.CNPJ = ':id');

delete
from INTEGRADORA_COOPERATIVA ic
where ic.CNPJ = ':id';