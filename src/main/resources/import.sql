-- Dados de exemplo carregados pelo Hibernate a cada inicialização (o banco é recriado do zero).
-- Os ids são UUID v7 fixos para que a ordem da listagem seja previsível.
CREATE UNIQUE INDEX categoria_nome_unico ON elixo.categoria_residuo (lower(btrim(nome)));
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000001', 'Celulares e smartphones', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000002', 'Computadores e notebooks', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000003', 'Monitores e televisores', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000004', 'Pilhas e baterias', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000005', 'Cabos, carregadores e acessórios', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000006', 'Eletrodomésticos pequenos', true, 0);
INSERT INTO elixo.categoria_residuo (id, nome, ativa, versao) VALUES ('01936b2a-0000-7000-8000-000000000007', 'Placas e componentes', false, 0);
