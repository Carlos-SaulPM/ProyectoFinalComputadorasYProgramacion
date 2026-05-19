-- root MariaDB
-- Pru3bas10.
-- user: userDev1
-- pass: Pruebas1

-- prender el server:
-- systemctl start mariadb

CREATE DATABASE puntoVenta;
USE puntoVenta;

CREATE USER 'userDev1'@'localhost' IDENTIFIED BY 'Pruebas1';
GRANT ALL PRIVILEGES ON puntoVenta.* TO 'userDev1'@'localhost';
FLUSH PRIVILEGES;

CREATE TABLE productos
(
    codigo         int AUTO_INCREMENT NOT NULL,
    descripcion    varchar(30) NOT NULL,
    precio         DECIMAL(10,2) NOT NULL,
    precio_compra  DECIMAL(10,2) DEFAULT 0.00,
    cantidad_stock int DEFAULT 10,
    url_imagen     varchar(255),
    primary key (codigo)
);

CREATE TABLE ventas
(
    codigo int AUTO_INCREMENT NOT NULL,
    fecha  datetime    default NOW(),
    total  DECIMAL(10,2) DEFAULT 0.00,
    estado varchar(20) DEFAULT 'completada',
    primary key (codigo)
);

CREATE TABLE itemsVenta
(
    codigo         int AUTO_INCREMENT NOT NULL,
    codigoVenta    int,
    codigoProducto int,
    cantidad       int DEFAULT 0,
    primary key (codigo)
);

ALTER TABLE itemsVenta
    ADD CONSTRAINT FK_ItemsVenta_Productos
        FOREIGN KEY (codigoProducto) REFERENCES productos (codigo);

ALTER TABLE itemsVenta
    ADD CONSTRAINT FK_ItemsVenta_Ventas
        FOREIGN KEY (codigoVenta) REFERENCES ventas (codigo);

INSERT INTO productos (descripcion, precio, url_imagen)
VALUES ('MotherBoard PC333', 45.30, 'https://m.media-amazon.com/images/I/81b-+-SieNL._AC_UF350,350_QL80_.jpg'),
       ('Placa de Red 100 Mbps', 15.75, 'https://www.trendnet.com/images/products/photos/TE100-PCIWN/te100-pciwn_d01_2.webp'),
       ('Microprocesador 1GHz', 112.90, 'https://m.media-amazon.com/images/I/41s1EysD+JL._AC_UF894,1000_QL80_.jpg'),
       ('Disco Rígido 7200 rpm', 84.10, 'https://m.media-amazon.com/images/I/71ijXHv0jHL._AC_SL1500_.jpg'),
       ('Access Point Wi-Fi 802.11g', 66.40, 'https://m.media-amazon.com/images/I/51pVi9OJ09L.jpg'),
       ('Placa de Red PCMCIA', 25.00, 'https://images.pcel.com/1600/Redes-Tarjetas-de-Red-para-Laptop-INTELLINET-66091-4ceaada46f473.jpg'),
       ('Hub USB 4 Puertos', 12.80, 'https://m.media-amazon.com/images/I/61cg1AdFLoL.jpg'),
       ('Mouse óptico', 33.60, 'https://m.media-amazon.com/images/I/61GMma2GZ8L._AC_UF1000,1000_QL80_.jpg'),
       ('Monitor 17 pulgadas', 175.50, 'https://m.media-amazon.com/images/I/71fauFX6yOL.jpg'),
       ('Gabinete Mid-Tower', 35.30, 'https://ddtech.mx/assets/uploads/de4a46be3a3fa64c5ef2bdf6320d5522.png'),
       ('Teclado Internet', 25.80, 'https://m.media-amazon.com/images/I/81G958Q1LmL.jpg'),
       ('Placa de Video 128 MB', 45.70, 'https://m.media-amazon.com/images/I/31L6G1ujQCL._AC_UF1000,1000_QL80_.jpg'),
       ('DVD-ROM 8x', 45.00, 'https://m.media-amazon.com/images/I/61dAcUIj2UL._AC_UF894,1000_QL80_.jpg');