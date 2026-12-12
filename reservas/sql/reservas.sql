-- Script de la base de datos del microservicio RESERVAS (Oracle)
-- spring.jpa.hibernate.ddl-auto=validate, así que las tablas deben existir antes de arrancar.
-- NO uses comillas ni minúsculas al crear los objetos: Oracle debe guardarlos en mayúsculas.

-- Si ya existía una tabla RESERVAS de otro proyecto (causa el error
-- "Schema validation: missing column [id] in table [reservas]"), elimínala primero:
-- DROP TABLE RESERVAS PURGE;
-- DROP SEQUENCE SEQ_RESERVAS;

CREATE TABLE RESERVAS (
    ID            NUMBER(19)   NOT NULL,
    HUESPED_ID    NUMBER(19)   NOT NULL,
    HABITACION_ID NUMBER(19)   NOT NULL,
    FECHA_INICIO  DATE         NOT NULL,
    FECHA_FIN     DATE         NOT NULL,
    ESTADO        VARCHAR2(20) NOT NULL,
    CONSTRAINT PK_RESERVAS PRIMARY KEY (ID)
);

CREATE SEQUENCE SEQ_RESERVAS START WITH 1 INCREMENT BY 1 NOCACHE;

CREATE INDEX IDX_RESERVAS_HUESPED ON RESERVAS (HUESPED_ID);
CREATE INDEX IDX_RESERVAS_HABITACION ON RESERVAS (HABITACION_ID);
