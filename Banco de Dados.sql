-- Banco para a Apresentação 💀☠️☠️💀

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `mydb` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci ;
USE `mydb` ;

-- -----------------------------------------------------
-- Table `mydb`.`nf`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`nf` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `numero` INT NOT NULL,
  `serie` VARCHAR(3) NOT NULL DEFAULT '00',
  `modelo` VARCHAR(2) NOT NULL DEFAULT '55',
  `tipo` ENUM('ENTRADA', 'SAIDA') NOT NULL DEFAULT 'SAIDA',
  `tipo_operacao` VARCHAR(40) NULL DEFAULT 'Venda',
  `data_emissao` DATE NOT NULL,
  `data_saida` DATE NULL DEFAULT NULL,
  `hora_saida` TIME NULL DEFAULT NULL,
  `chave_acesso` CHAR(44) NULL DEFAULT NULL,
  `protocolo` VARCHAR(20) NULL DEFAULT NULL,
  `data_protocolo` DATETIME NULL DEFAULT NULL,
  `natureza_operacao` VARCHAR(120) NULL DEFAULT 'VENDA DEMONSTRATIVA DE MERCADORIA',
  `cliente_nome` VARCHAR(150) NOT NULL,
  `cliente_cpf_cnpj` VARCHAR(20) NOT NULL,
  `cliente_ie` VARCHAR(20) NULL DEFAULT 'ISENTO',
  `cliente_telefone` VARCHAR(20) NULL DEFAULT NULL,
  `cliente_email` VARCHAR(150) NULL DEFAULT NULL,
  `cliente_cep` VARCHAR(10) NULL DEFAULT NULL,
  `cliente_logradouro` VARCHAR(150) NULL DEFAULT NULL,
  `cliente_numero_residencia` VARCHAR(10) NULL DEFAULT NULL,
  `cliente_bairro` VARCHAR(100) NULL DEFAULT NULL,
  `cliente_cidade` VARCHAR(100) NULL DEFAULT NULL,
  `cliente_estado` VARCHAR(50) NULL DEFAULT NULL,
  `cliente_complemento` VARCHAR(150) NULL DEFAULT NULL,
  `valor_produtos` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_frete` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_seguro` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_desconto` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_outras_despesas` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_ipi` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `base_icms` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_icms` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `base_icms_st` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_icms_st` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_total_nota` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `transp_nome` VARCHAR(150) NULL DEFAULT NULL,
  `transp_cpf_cnpj` VARCHAR(20) NULL DEFAULT NULL,
  `transp_ie` VARCHAR(20) NULL DEFAULT NULL,
  `transp_endereco` VARCHAR(180) NULL DEFAULT NULL,
  `transp_cidade` VARCHAR(80) NULL DEFAULT NULL,
  `transp_uf` CHAR(2) NULL DEFAULT NULL,
  `transp_placa` VARCHAR(10) NULL DEFAULT NULL,
  `frete_conta` VARCHAR(30) NULL DEFAULT '9 - SEM FRETE',
  `volume_qtd` INT NOT NULL DEFAULT '0',
  `volume_especie` VARCHAR(40) NULL DEFAULT NULL,
  `volume_peso_bruto` DECIMAL(10,3) NOT NULL DEFAULT '0.000',
  `volume_peso_liq` DECIMAL(10,3) NOT NULL DEFAULT '0.000',
  `forma_pagamento` VARCHAR(40) NULL DEFAULT NULL,
  `data_vencimento` DATE NULL DEFAULT NULL,
  `valor_pago` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `observacoes` TEXT NULL DEFAULT NULL,
  `data_cadastro` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `data_atualizacao` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uq_nf_numero_serie_modelo` (`numero` ASC, `serie` ASC, `modelo` ASC),
  INDEX `idx_nf_cliente` (`cliente_nome` ASC),
  INDEX `idx_nf_data` (`data_emissao` ASC),
  INDEX `idx_nf_chave` (`chave_acesso` ASC))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`nf_item`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`nf_item` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nf_id` INT NOT NULL,
  `item_numero` INT NOT NULL,
  `codigo` VARCHAR(30) NOT NULL,
  `descricao` VARCHAR(180) NOT NULL,
  `categoria` VARCHAR(80) NULL DEFAULT NULL,
  `ncm` VARCHAR(10) NULL DEFAULT NULL,
  `cst` VARCHAR(4) NULL DEFAULT '000',
  `cfop` VARCHAR(5) NULL DEFAULT '5102',
  `unidade` VARCHAR(6) NULL DEFAULT 'UN',
  `quantidade` DECIMAL(12,4) NOT NULL DEFAULT '0.0000',
  `valor_unitario` DECIMAL(12,4) NOT NULL DEFAULT '0.0000',
  `valor_total` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `base_icms` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_icms` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_ipi` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `aliq_icms` DECIMAL(5,2) NOT NULL DEFAULT '0.00',
  `aliq_ipi` DECIMAL(5,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uq_nf_item_numero` (`nf_id` ASC, `item_numero` ASC),
  INDEX `idx_item_nf` (`nf_id` ASC),
  CONSTRAINT `fk_item_nf`
    FOREIGN KEY (`nf_id`)
    REFERENCES `mydb`.`nf` (`id`)
    ON DELETE CASCADE
    ON UPDATE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`nf_sequencia`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`nf_sequencia` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `serie` VARCHAR(3) NOT NULL DEFAULT '00',
  `tipo` ENUM('ENTRADA', 'SAIDA') NOT NULL DEFAULT 'SAIDA',
  `ultimo_num` INT NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE INDEX `uq_serie_tipo` (`serie` ASC, `tipo` ASC))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`ordemservico`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`ordemservico` (
  `idOrdem_Servico` INT NOT NULL AUTO_INCREMENT,
  `codigo` VARCHAR(30) NOT NULL,
  `serie` VARCHAR(10) NOT NULL,
  `data_emissao` VARCHAR(12) NOT NULL,
  `tipo` VARCHAR(50) NOT NULL,
  `cpf_cnpj_cliente` VARCHAR(20) NOT NULL,
  `nome_cliente` VARCHAR(150) NOT NULL,
  `telefone_cliente` VARCHAR(20) NULL DEFAULT NULL,
  `email_cliente` VARCHAR(150) NULL DEFAULT NULL,
  `cpf_cnpj_fornecedor` VARCHAR(20) NOT NULL,
  `nome_fornecedor` VARCHAR(150) NOT NULL,
  `telefone_fornecedor` VARCHAR(20) NULL DEFAULT NULL,
  `email_fornecedor` VARCHAR(150) NULL DEFAULT NULL,
  `forma_pagamento` VARCHAR(50) NULL DEFAULT NULL,
  `data_vencimento` VARCHAR(12) NULL DEFAULT NULL,
  `observacoes` TEXT NULL DEFAULT NULL,
  `data_cadastro` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `situacao` VARCHAR(15) NULL DEFAULT NULL,
  `Data_Situacao` TIMESTAMP NULL DEFAULT NULL,
  PRIMARY KEY (`idOrdem_Servico`),
  UNIQUE INDEX `uq_os_codigo_serie` (`codigo` ASC, `serie` ASC),
  INDEX `idx_os_cliente` (`nome_cliente` ASC),
  INDEX `idx_os_emissao` (`data_emissao` ASC))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`objetos_os`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`objetos_os` (
  `idObjetos_OS` INT NOT NULL AUTO_INCREMENT,
  `id_os` INT NOT NULL,
  `codigo` VARCHAR(30) NOT NULL,
  `nome` VARCHAR(150) NOT NULL,
  `marca` VARCHAR(80) NULL DEFAULT NULL,
  `categoria` VARCHAR(80) NULL DEFAULT NULL,
  PRIMARY KEY (`idObjetos_OS`),
  INDEX `idx_objetos_os_ordem` (`id_os` ASC),
  CONSTRAINT `fk_objetos_os_ordem`
    FOREIGN KEY (`id_os`)
    REFERENCES `mydb`.`ordemservico` (`idOrdem_Servico`)
    ON DELETE CASCADE
    ON UPDATE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`pessoas`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`pessoas` (
  `idPessoas` INT NOT NULL AUTO_INCREMENT,
  `CNPJ` VARCHAR(20) NULL DEFAULT NULL,
  `IE` VARCHAR(20) NULL DEFAULT NULL,
  `Tipo` VARCHAR(50) NULL DEFAULT NULL,
  `Contato` VARCHAR(100) NULL DEFAULT NULL,
  `Emial` VARCHAR(150) NULL DEFAULT NULL,
  `OBS` TEXT NULL DEFAULT NULL,
  `Nome` VARCHAR(150) NULL DEFAULT NULL,
  `Diferencial` INT NULL DEFAULT NULL COMMENT '0 = Cliente, 1 = Fornecedor',
  `cep` VARCHAR(20) NULL DEFAULT NULL,
  `logradouro` VARCHAR(150) NULL DEFAULT NULL,
  `numero_residencia` VARCHAR(20) NULL DEFAULT NULL,
  `bairro` VARCHAR(100) NULL DEFAULT NULL,
  `cidade` VARCHAR(100) NULL DEFAULT NULL,
  `estado` VARCHAR(2) NULL DEFAULT NULL,
  `complemento` VARCHAR(150) NULL DEFAULT NULL,
  PRIMARY KEY (`idPessoas`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`produtos_os`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`produtos_os` (
  `idProdutos_OS` INT NOT NULL AUTO_INCREMENT,
  `id_os` INT NOT NULL,
  `codigo` VARCHAR(30) NOT NULL,
  `nome` VARCHAR(150) NOT NULL,
  `quantidade` DECIMAL(12,2) NOT NULL DEFAULT '1.00',
  `valor_unitario` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_total` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`idProdutos_OS`),
  INDEX `idx_produtos_os_ordem` (`id_os` ASC),
  CONSTRAINT `fk_produtos_os_ordem`
    FOREIGN KEY (`id_os`)
    REFERENCES `mydb`.`ordemservico` (`idOrdem_Servico`)
    ON DELETE CASCADE
    ON UPDATE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`produtoservicos`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`produtoservicos` (
  `idProdutoServicos` INT NOT NULL AUTO_INCREMENT,
  `Nome` VARCHAR(80) NULL DEFAULT NULL,
  `Descricao` VARCHAR(120) NULL DEFAULT NULL,
  `Preco` DECIMAL(12,2) NULL DEFAULT NULL,
  `Codigo_Barras` VARCHAR(45) NULL DEFAULT NULL,
  `Quantidade` INT NULL DEFAULT NULL,
  `Medida` VARCHAR(15) NULL DEFAULT NULL,
  `Categoria` VARCHAR(15) NULL DEFAULT NULL,
  `Marca` VARCHAR(120) NULL DEFAULT NULL,
  `Diferencial` INT NULL DEFAULT NULL,
  `Pessoas_idPessoas` INT NULL DEFAULT NULL,
  PRIMARY KEY (`idProdutoServicos`),
  INDEX `idx_produtos_pessoas` (`Pessoas_idPessoas` ASC),
  CONSTRAINT `fk_produtos_pessoas`
    FOREIGN KEY (`Pessoas_idPessoas`)
    REFERENCES `mydb`.`pessoas` (`idPessoas`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`servico_os`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`servico_os` (
  `idServico_OS` INT NOT NULL AUTO_INCREMENT,
  `id_os` INT NOT NULL,
  `codigo` VARCHAR(30) NOT NULL,
  `nome` VARCHAR(150) NOT NULL,
  `quantidade` DECIMAL(12,2) NOT NULL DEFAULT '1.00',
  `unidade` VARCHAR(5) NOT NULL,
  `valor_unitario` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  `valor_total` DECIMAL(12,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`idServico_OS`),
  INDEX `idx_servico_os_ordem` (`id_os` ASC),
  CONSTRAINT `fk_servico_os_ordem`
    FOREIGN KEY (`id_os`)
    REFERENCES `mydb`.`ordemservico` (`idOrdem_Servico`)
    ON DELETE CASCADE
    ON UPDATE CASCADE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;


-- -----------------------------------------------------
-- Table `mydb`.`usuario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`usuario` (
  `idUsuario` INT NOT NULL AUTO_INCREMENT,
  `Nome` VARCHAR(80) NOT NULL,
  `Senha` VARCHAR(255) NULL DEFAULT NULL,
  `Nivel` INT NULL DEFAULT NULL,
  `Obs` VARCHAR(100) NULL DEFAULT NULL,
  PRIMARY KEY (`idUsuario`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_unicode_ci;

INSERT INTO usuario (Nome, Senha, Nivel, Obs) VALUES ('admin', 'admin', 0, 'Sla OQ');


USE `mydb` ;

-- -----------------------------------------------------
-- Placeholder table for view `mydb`.`vw_nf_completa`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `mydb`.`vw_nf_completa` (`id` INT, `numero` INT, `serie` INT, `modelo` INT, `tipo` INT, `tipo_operacao` INT, `data_emissao` INT, `data_saida` INT, `hora_saida` INT, `chave_acesso` INT, `protocolo` INT, `data_protocolo` INT, `natureza_operacao` INT, `cliente_nome` INT, `cliente_cpf_cnpj` INT, `cliente_ie` INT, `cliente_telefone` INT, `cliente_email` INT, `cliente_cep` INT, `cliente_logradouro` INT, `cliente_numero_residencia` INT, `cliente_bairro` INT, `cliente_cidade` INT, `cliente_estado` INT, `cliente_complemento` INT, `valor_produtos` INT, `valor_frete` INT, `valor_seguro` INT, `valor_desconto` INT, `valor_outras_despesas` INT, `valor_ipi` INT, `base_icms` INT, `valor_icms` INT, `base_icms_st` INT, `valor_icms_st` INT, `valor_total_nota` INT, `transp_nome` INT, `transp_cpf_cnpj` INT, `transp_ie` INT, `transp_endereco` INT, `transp_cidade` INT, `transp_uf` INT, `transp_placa` INT, `frete_conta` INT, `volume_qtd` INT, `volume_especie` INT, `volume_peso_bruto` INT, `volume_peso_liq` INT, `forma_pagamento` INT, `data_vencimento` INT, `valor_pago` INT, `observacoes` INT, `data_cadastro` INT, `data_atualizacao` INT, `qtd_itens` INT);

-- -----------------------------------------------------
-- View `mydb`.`vw_nf_completa`
-- -----------------------------------------------------
DROP TABLE IF EXISTS `mydb`.`vw_nf_completa`;
USE `mydb`;
CREATE OR REPLACE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `mydb`.`vw_nf_completa` AS select `n`.`id` AS `id`,`n`.`numero` AS `numero`,`n`.`serie` AS `serie`,`n`.`modelo` AS `modelo`,`n`.`tipo` AS `tipo`,`n`.`tipo_operacao` AS `tipo_operacao`,`n`.`data_emissao` AS `data_emissao`,`n`.`data_saida` AS `data_saida`,`n`.`hora_saida` AS `hora_saida`,`n`.`chave_acesso` AS `chave_acesso`,`n`.`protocolo` AS `protocolo`,`n`.`data_protocolo` AS `data_protocolo`,`n`.`natureza_operacao` AS `natureza_operacao`,`n`.`cliente_nome` AS `cliente_nome`,`n`.`cliente_cpf_cnpj` AS `cliente_cpf_cnpj`,`n`.`cliente_ie` AS `cliente_ie`,`n`.`cliente_telefone` AS `cliente_telefone`,`n`.`cliente_email` AS `cliente_email`,`n`.`cliente_cep` AS `cliente_cep`,`n`.`cliente_logradouro` AS `cliente_logradouro`,`n`.`cliente_numero_residencia` AS `cliente_numero_residencia`,`n`.`cliente_bairro` AS `cliente_bairro`,`n`.`cliente_cidade` AS `cliente_cidade`,`n`.`cliente_estado` AS `cliente_estado`,`n`.`cliente_complemento` AS `cliente_complemento`,`n`.`valor_produtos` AS `valor_produtos`,`n`.`valor_frete` AS `valor_frete`,`n`.`valor_seguro` AS `valor_seguro`,`n`.`valor_desconto` AS `valor_desconto`,`n`.`valor_outras_despesas` AS `valor_outras_despesas`,`n`.`valor_ipi` AS `valor_ipi`,`n`.`base_icms` AS `base_icms`,`n`.`valor_icms` AS `valor_icms`,`n`.`base_icms_st` AS `base_icms_st`,`n`.`valor_icms_st` AS `valor_icms_st`,`n`.`valor_total_nota` AS `valor_total_nota`,`n`.`transp_nome` AS `transp_nome`,`n`.`transp_cpf_cnpj` AS `transp_cpf_cnpj`,`n`.`transp_ie` AS `transp_ie`,`n`.`transp_endereco` AS `transp_endereco`,`n`.`transp_cidade` AS `transp_cidade`,`n`.`transp_uf` AS `transp_uf`,`n`.`transp_placa` AS `transp_placa`,`n`.`frete_conta` AS `frete_conta`,`n`.`volume_qtd` AS `volume_qtd`,`n`.`volume_especie` AS `volume_especie`,`n`.`volume_peso_bruto` AS `volume_peso_bruto`,`n`.`volume_peso_liq` AS `volume_peso_liq`,`n`.`forma_pagamento` AS `forma_pagamento`,`n`.`data_vencimento` AS `data_vencimento`,`n`.`valor_pago` AS `valor_pago`,`n`.`observacoes` AS `observacoes`,`n`.`data_cadastro` AS `data_cadastro`,`n`.`data_atualizacao` AS `data_atualizacao`,(select count(0) from `mydb`.`nf_item` `i` where (`i`.`nf_id` = `n`.`id`)) AS `qtd_itens` from `mydb`.`nf` `n`;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;