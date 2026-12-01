-- Dados iniciais de demonstracao para testes.
-- Dados iniciais de demonstracao para testes.
-- Dados iniciais de demonstracao para testes.

BEGIN;

-- Dados iniciais de demonstracao para testes.
INSERT INTO caverna
    (nome_caverna, cod_cad_ambiental, municipio, uf, altitude, ultima_insp,
     ind_acesso, extensao, latitude, longitude, datum_geodesico)
VALUES
    ('Caverna da Esperanca', 'PB0001', 'Joao Pessoa', 'PB', 120.00,
     DATE '2025-10-15', TRUE, 350.000, -7.119500, -34.845000, 'SIRGAS2000'),
    ('Gruta do Lajedo', 'PB0002', 'Cabaceiras', 'PB', 390.00,
     DATE '2025-11-10', TRUE, 180.000, -7.488000, -36.286000, 'SIRGAS2000');

-- Dados iniciais de demonstracao para testes.
INSERT INTO setor_pesquisa
    (denominacao, nivel_dificuldade, profuncidade_maxima, extensao, descricao,
     risco_inundacao, condicao_corrente, caverna_id)
SELECT 'Galeria Principal', 'MODERADO', 24.500, 120.000,
       'Trecho principal para levantamento topografico', 'BAIXO', 'EXCELENTE', c.id_caverna
FROM caverna c WHERE c.cod_cad_ambiental = 'PB0001';

INSERT INTO setor_pesquisa
    (denominacao, nivel_dificuldade, profuncidade_maxima, extensao, descricao,
     risco_inundacao, condicao_corrente, caverna_id)
SELECT 'Conduto Leste', 'BAIXO', 12.000, 60.000,
       'Trecho de visita e coleta superficial', 'BAIXO', 'UMIDO_ESCORREGADIO', c.id_caverna
FROM caverna c WHERE c.cod_cad_ambiental = 'PB0002';

-- Dados iniciais de demonstracao para testes.
INSERT INTO pessoa
    (cpf, nome, dt_nasc, email, fone, ativo, logradouro, numero, complemento,
     bairro, cidade, unidade_fed, cep)
VALUES
    ('123.456.789-01', 'Ana Pesquisadora', DATE '1995-04-12', 'ana@subtours.test',
     '83999990001', TRUE, 'Rua das Ciencias', '100', 'Apto 2', 'Centro',
     'Joao Pessoa', 'PB', '58000-000'),
    ('234.567.890-12', 'Bruno Guia', DATE '1988-08-20', 'bruno@subtours.test',
     '83999990002', TRUE, 'Rua da Serra', '25', NULL, 'Centro',
     'Cabaceiras', 'PB', '58480-000');

INSERT INTO pessoa_pesquisador
    (id_pessoa, registro_inst, area_pesq, titulacao, valor_diario_bolsa)
SELECT id_pessoa, 'IFPB-PESQ-001', 'Geologia', 'MESTRADO', 250.00
FROM pessoa WHERE cpf = '123.456.789-01';

INSERT INTO pessoa_guia_espeleologia
    (id_pessoa, num_credenc, nivel_certif, validade_certif, qntd_expedicoes)
SELECT id_pessoa, 'GUIA-001', 2, DATE '2028-12-31', 18
FROM pessoa WHERE cpf = '234.567.890-12';

-- Dados iniciais de demonstracao para testes.
INSERT INTO equipamento
    (cod_patrimonial, nome, tipo, fabricante, valor, data_compra,
     situ_operacional, exige_calibracao, data_ultima_manuntencao)
VALUES
    ('EQ0001', 'Receptor GPS', 'NAVEGACAO', 'Garmin', 1800.00, DATE '2024-02-10',
     'DISPONIVEL', TRUE, DATE '2025-08-01'),
    ('EQ0002', 'Capacete', 'SEGURANCA', 'Task', 320.00, DATE '2024-05-18',
     'DISPONIVEL', FALSE, DATE '2025-07-01');

INSERT INTO plano_seg
    (proceds_evac, ponto_enctr, tempo_sem_comunic, fone_emerg, precisa_med, mapa)
VALUES
    ('Interromper a atividade, reunir o grupo e retornar pela rota sinalizada.',
     'Entrada da caverna', TIME '00:15', '83999998888', FALSE, NULL);

INSERT INTO autorizacao_ambiental
    (num_autoriz, orgao_emissor, dt_emissao, validade, situacao, obs, pdf_ass)
VALUES
    ('A01', 'Orgao Ambiental PB', DATE '2025-11-01', DATE '2027-11-01',
     'ATIVO', 'Documento demonstrativo para testes.', decode('255044462d312e34', 'hex'));

INSERT INTO relatorio
    (titulo, resumo, data_submissao, num_paginas, arq_completo,
     situacao_aprovacao, publicacao_aprovada)
VALUES
    ('Relatorio de reconhecimento', 'Relatorio demonstrativo da expedicao.',
     DATE '2025-10-01', 2, decode('255044462d312e34', 'hex'), 'PENDENTE', FALSE);

-- Dados iniciais de demonstracao para testes.
INSERT INTO expedicao
    (cod_exped, titulo, objetivo, inicio, termino, orcamento, custo,
     qntd_particps, situacao, canclmnt_emerg, carvena_id, plan_seg_id,
     autoriz_id, relat_id)
SELECT 'EXP20260000001', 'Levantamento inicial', 'Mapear galerias e coletar dados',
       CURRENT_TIMESTAMP + INTERVAL '14 days', CURRENT_TIMESTAMP + INTERVAL '16 days',
       5000.00, 0.00, 2, 'PLANEJADA', FALSE, c.id_caverna,
       ps.id_plan_seg, aa.id_autoriz_amb, r.id_rel
FROM caverna c
CROSS JOIN plano_seg ps
CROSS JOIN autorizacao_ambiental aa
CROSS JOIN relatorio r
WHERE c.cod_cad_ambiental = 'PB0001'
  AND aa.num_autoriz = 'A01'
  AND r.titulo = 'Relatorio de reconhecimento';

INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'PESQUISADOR', CURRENT_DATE, 250.00, 2, FALSE,
       'Participacao demonstrativa', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '123.456.789-01' AND e.cod_exped = 'EXP20260000001';

INSERT INTO participacao
    (papel_expedicap, data_confirmacao, valor_diaria, quantidade_dias, presenca,
     observacoes, pessoa_id, exped_id)
SELECT 'GUIA', CURRENT_DATE, 300.00, 2, FALSE,
       'Acompanhamento e orientacao do grupo', p.id_pessoa, e.id_expedicao
FROM pessoa p CROSS JOIN expedicao e
WHERE p.cpf = '234.567.890-12' AND e.cod_exped = 'EXP20260000001';

INSERT INTO utilizacao_equipamento
    (responsavel_id, equip_id, exped_id, datahora_retirada, previsao_devolucao,
     data_devolucao, estado_saida, estado_retorno, custo_avaria)
SELECT p.id_pessoa, eq.id_equipamento, e.id_expedicao,
       CURRENT_TIMESTAMP + INTERVAL '14 days', CURRENT_DATE + 16,
       NULL, 'BOM', NULL, NULL
FROM pessoa p CROSS JOIN equipamento eq CROSS JOIN expedicao e
WHERE p.cpf = '234.567.890-12' AND eq.cod_patrimonial = 'EQ0001'
  AND e.cod_exped = 'EXP20260000001';

INSERT INTO coleta_cientifica
    (setor_id, pesquisador_id, data_hora, metodo_empregado, descricao_ponto,
     temperatura, umidade_relativa, profundidade, obs, situacao_validacao,
     expedicao_id)
SELECT s.id_setor, pes.id_pessoa, CURRENT_TIMESTAMP,
       'Medicao e registro em campo', 'Ponto proximo a entrada',
       22.50, 0.750, 4.500, 'Coleta de demonstracao', 'EM_ABERTO', e.id_expedicao
FROM setor_pesquisa s
JOIN caverna c ON c.id_caverna = s.caverna_id
JOIN pessoa pes ON pes.cpf = '123.456.789-01'
JOIN expedicao e ON e.cod_exped = 'EXP20260000001'
WHERE c.cod_cad_ambiental = 'PB0001' AND s.denominacao = 'Galeria Principal';

INSERT INTO amostra_cientifica
    (cod_amostra, categoria, massa, volume, unidade_medida, data_acondicionamento,
     condicao_conservacao, material_perigoso, fotografia, observacoes, coleta_id)
SELECT 'AM0001', 'GEOLOGICA', 125.500000, NULL, 'G', CURRENT_DATE,
       'BOA', FALSE, NULL, 'Amostra demonstrativa sem risco', cc.id_coleta_cientifica
FROM coleta_cientifica cc
WHERE cc.metodo_empregado = 'Medicao e registro em campo';

COMMIT;

