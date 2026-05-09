CREATE DATABASE CulinaryStudioDB;
GO
USE CulinaryStudioDB;
GO

CREATE TABLE Kitchen (
    KitchenID INT PRIMARY KEY IDENTITY,
    Name NVARCHAR(100),
    Type NVARCHAR(50),
    Capacity INT
);

CREATE TABLE Chef (
    ChefID INT PRIMARY KEY IDENTITY,
    Name NVARCHAR(100),
    Specialty NVARCHAR(100),
    Bio NVARCHAR(500)
);

CREATE TABLE Workshop (
    WorkshopID INT PRIMARY KEY IDENTITY,
    Title NVARCHAR(100),
    Technique NVARCHAR(100),
    ChefID INT FOREIGN KEY REFERENCES Chef(ChefID),
    KitchenID INT FOREIGN KEY REFERENCES Kitchen(KitchenID),
    ScheduledDateTime DATETIME
);

CREATE TABLE Student (
    StudentID INT PRIMARY KEY IDENTITY,
    Name NVARCHAR(100),
    Email NVARCHAR(100),
    Phone NVARCHAR(20)
);

CREATE TABLE Enrollment (
    EnrollmentID INT PRIMARY KEY IDENTITY,
    StudentID INT FOREIGN KEY REFERENCES Student(StudentID),
    WorkshopID INT FOREIGN KEY REFERENCES Workshop(WorkshopID),
    EnrollmentDate DATE,
    PaymentStatus NVARCHAR(20)
);

CREATE TABLE Supplier (
    SupplierID INT PRIMARY KEY IDENTITY,
    Name NVARCHAR(100),
    ContactInfo NVARCHAR(100),
    Location NVARCHAR(100)
);

CREATE TABLE Ingredient (
    IngredientID INT PRIMARY KEY IDENTITY,
    Name NVARCHAR(100),
    UnitOfMeasurement NVARCHAR(20)
);

CREATE TABLE IngredientDelivery (
    DeliveryID INT PRIMARY KEY IDENTITY,
    SupplierID INT FOREIGN KEY REFERENCES Supplier(SupplierID),
    DeliveryDate DATE
);

CREATE TABLE IngredientBatch (
    BatchID INT PRIMARY KEY IDENTITY,
    DeliveryID INT FOREIGN KEY REFERENCES IngredientDelivery(DeliveryID),
    IngredientID INT FOREIGN KEY REFERENCES Ingredient(IngredientID),
    Quantity DECIMAL(10,2),
    ExpirationDate DATE
);

CREATE TABLE BatchUsage (
    UsageID INT PRIMARY KEY IDENTITY,
    BatchID INT FOREIGN KEY REFERENCES IngredientBatch(BatchID),
    WorkshopID INT FOREIGN KEY REFERENCES Workshop(WorkshopID),
    QuantityConsumed DECIMAL(10,2),
    Station NVARCHAR(50)
);

ALTER TABLE Workshop ALTER COLUMN ChefID INT NOT NULL;
ALTER TABLE Workshop ALTER COLUMN KitchenID INT NOT NULL;
ALTER TABLE Enrollment ALTER COLUMN StudentID INT NOT NULL;
ALTER TABLE Enrollment ALTER COLUMN WorkshopID INT NOT NULL;
ALTER TABLE IngredientDelivery ALTER COLUMN SupplierID INT NOT NULL;
ALTER TABLE IngredientBatch ALTER COLUMN DeliveryID INT NOT NULL;
ALTER TABLE IngredientBatch ALTER COLUMN IngredientID INT NOT NULL;
ALTER TABLE BatchUsage ALTER COLUMN BatchID INT NOT NULL;
ALTER TABLE BatchUsage ALTER COLUMN WorkshopID INT NOT NULL;
