-- Script de la base de datos del microservicio HUESPED (Oracle)
-- spring.jpa.hibernate.ddl-auto=validate, así que las tablas deben existir antes de arrancar.
-- NO uses comillas ni minúsculas al crear los objetos: Oracle debe guardarlos en mayúsculas.

-- Si ya existía una tabla HUESPED de otro proyecto, elimínala primero:
-- DROP TABLE HUESPED PURGE;
-- DROP SEQUENCE SEQ_HUESPED;

CREATE TABLE HUESPED (
    ID              NUMBER(19)     NOT NULL,
    NOMBRES         VARCHAR2(50)   NOT NULL,
    APELLIDOS       VARCHAR2(80)   NOT NULL,
    DNI             VARCHAR2(8)    NOT NULL,
    CORREO          VARCHAR2(100)  NOT NULL,
    TELEFONO        VARCHAR2(9)    NOT NULL,
    FECHA_NACIMIENTO DATE          NOT NULL,
    CONSTRAINT PK_HUESPED PRIMARY KEY (ID),
    CONSTRAINT UQ_HUESPED_DNI UNIQUE (DNI),
    CONSTRAINT UQ_HUESPED_CORREO UNIQUE (CORREO)
);

CREATE SEQUENCE SEQ_HUESPED START WITH 1 INCREMENT BY 1 NOCACHE;
