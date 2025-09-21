# Account Management API

API REST desarrollada con **Spring Boot** y **Oracle** que permite gestionar clientes, cuentas y transacciones.  
Incluye operaciones de **depósito**, **retiro** y **consulta de historial de transacciones**.

---

## Requisitos previos
- Java 17+
- **Spring Boot 3**
- **Spring Data JPA**
- **Maven**
- **Lombok**
- Oracle Database (probado en Oracle con `freepdb1`)
- Postman (para importar la colección de pruebas)

---


---

## ⚙️ Configuración y ejecución

### 1. Requisitos previos
- Oracle Database corriendo en `localhost:1521`, service name: `freepdb1`
- Usuario `creative` con permisos de creación de tablas y ejecución de procedimientos
- Java 17 y Maven instalados

### 2. Variables de conexión (application.properties)
```properties
spring.application.name=creative

spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/freepdb1
spring.datasource.username=creative
spring.datasource.password=0000
spring.datasource.driver-class-name=oracle.jdbc.OracleDriver

spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=none
```
---


---

## Instrucciones de ejecución

### Usando Maven
```bash
mvn clean install
mvn spring-boot:run
```
### Scripts SQL creacion de tablas
```sql
-- Secuencias
CREATE SEQUENCE customer_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE account_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE transaction_seq START WITH 1 INCREMENT BY 1;

-- Tablas
CREATE TABLE customers (
  id NUMBER PRIMARY KEY,
  nombre VARCHAR2(100) NOT NULL,
  email VARCHAR2(100) NOT NULL UNIQUE
);

CREATE TABLE accounts (
  id NUMBER PRIMARY KEY,
  customer_id NUMBER NOT NULL,
  numero_cuenta VARCHAR2(50) NOT NULL UNIQUE,
  saldo NUMBER(19,2) DEFAULT 0,
  CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

CREATE TABLE transactions (
  id NUMBER PRIMARY KEY,
  account_id NUMBER NOT NULL,
  monto NUMBER(19,2) NOT NULL,
  tipo VARCHAR2(10) NOT NULL,
  fecha_hora DATE DEFAULT SYSDATE,
  CONSTRAINT fk_trans_account FOREIGN KEY (account_id) REFERENCES accounts(id)
);


-- Insertar primer customer y su cuenta
INSERT INTO customers (id, nombre, email)
VALUES (customer_seq.NEXTVAL, 'Jesus Linares', 'jesus.linares@example.com');

INSERT INTO accounts (id, customer_id, numero_cuenta, saldo)
VALUES (account_seq.NEXTVAL, customer_seq.CURRVAL, 'ACC1001', 1000.00);

-- Insertar segundo customer y su cuenta
INSERT INTO customers (id, nombre, email)
VALUES (customer_seq.NEXTVAL, 'María Gómez', 'maria.gomez@example.com');

INSERT INTO accounts (id, customer_id, numero_cuenta, saldo)
VALUES (account_seq.NEXTVAL, customer_seq.CURRVAL, 'ACC1002', 250.50);
```
---


---
### Scripts SQL procedimientos almacenados
```sql
-- sp_abonarCuenta
create or replace PROCEDURE sp_abonarCuenta(p_accountId IN NUMBER, p_monto IN NUMBER, p_txn_id OUT NUMBER, p_new_saldo OUT NUMBER) IS
  v_count NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_count FROM accounts WHERE id = p_accountId;
  IF v_count = 0 THEN
    RAISE_APPLICATION_ERROR(-20001, 'Cuenta no existe');
  END IF;

  UPDATE accounts SET saldo = saldo + p_monto WHERE id = p_accountId
  RETURNING saldo INTO p_new_saldo;

  INSERT INTO transactions(id, account_id, monto, tipo, fecha_hora)
  VALUES (transaction_seq.NEXTVAL, p_accountId, p_monto, 'ABONO', SYSDATE)
  RETURNING id INTO p_txn_id;

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    RAISE;
END sp_abonarCuenta;


-- sp_retirarCuenta
create or replace PROCEDURE sp_retirarCuenta(p_accountId IN NUMBER, p_monto IN NUMBER, p_txn_id OUT NUMBER, p_new_saldo OUT NUMBER) IS
  v_saldo NUMBER;
BEGIN
  SELECT saldo INTO v_saldo FROM accounts WHERE id = p_accountId FOR UPDATE;
  IF v_saldo IS NULL THEN
    RAISE_APPLICATION_ERROR(-20001, 'Cuenta no existe');
  END IF;

  IF v_saldo < p_monto THEN
    RAISE_APPLICATION_ERROR(-20002, 'Saldo insuficiente');
  END IF;

  UPDATE accounts SET saldo = saldo - p_monto WHERE id = p_accountId
  RETURNING saldo INTO p_new_saldo;

  INSERT INTO transactions(id, account_id, monto, tipo, fecha_hora)
  VALUES (transaction_seq.NEXTVAL, p_accountId, p_monto, 'RETIRO', SYSDATE)
  RETURNING id INTO p_txn_id;

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    RAISE;
END sp_retirarCuenta;
```
---


---
### Endpoints principales
```bash
POST /accounts/{id}/deposit -> abonar

POST /accounts/{id}/withdraw -> retirar

GET /accounts/{id}/transactions -> historial de transacciones
```

### Depositos
```bash
POST /accounts/1/deposit

Json 
{
  "amount": 200.00
}

Response
{
  "status": 200,
  "message": "Depósito realizado con éxito",
  "accountId": 1,
  "amount": 200.0,
  "timestamp": "2025-09-20T22:00:00"
}
```

### Retiros
```bash
POST /accounts/1/withdraw

Json 
{
  "amount": 200.00
}

Response (saldo insuficiente)
{
  "status": 400,
  "message": "Saldo insuficiente",
  "timestamp": "2025-09-20T22:05:00"
}

```
### Colección de postman
```properties
https://web.postman.co/workspace/eb94016f-ef1a-4318-9c97-5bdeb0543f2e/collection/8108784-731f1ce1-4f96-4d25-8ec2-2a5e17b86031?action=share&source=copy-link&creator=8108784
```
"# ManageBankRegister" 
