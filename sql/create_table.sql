CREATE DATABASE QuanLyLichLamViec;
GO

USE QuanLyLichLamViec;
GO

CREATE TABLE Employees (
    employee_id INT PRIMARY KEY IDENTITY(1,1),

    full_name NVARCHAR(100) NOT NULL
);
GO

CREATE TABLE Schedules (

    schedule_id INT PRIMARY KEY IDENTITY(1,1),

    start_date DATE NOT NULL,

    end_date DATE NOT NULL,

    CONSTRAINT CK_Schedules_Date
    CHECK (start_date <= end_date),

    CONSTRAINT UQ_Schedules
    UNIQUE (start_date, end_date)
);
GO

CREATE TABLE Shifts (

    shift_id INT PRIMARY KEY IDENTITY(1,1),

    schedule_id INT NOT NULL,

    work_date DATE NOT NULL,

    shift_type VARCHAR(20) NOT NULL,

    status VARCHAR(20) NOT NULL,

    CONSTRAINT FK_Shifts_Schedules
    FOREIGN KEY (schedule_id)
    REFERENCES Schedules(schedule_id)
    ON DELETE CASCADE,

    CONSTRAINT CK_Shift_Type
    CHECK (
        shift_type IN ('MORNING', 'AFTERNOON')
    ),

    CONSTRAINT CK_Shift_Status
    CHECK (
        status IN ('ACTIVE', 'OFF')
    )
);
GO

CREATE TABLE Availability (

    employee_id INT NOT NULL,

    shift_id INT NOT NULL,

    PRIMARY KEY (employee_id, shift_id),

    CONSTRAINT FK_Availability_Employees
    FOREIGN KEY (employee_id)
    REFERENCES Employees(employee_id)
    ON DELETE CASCADE,

    CONSTRAINT FK_Availability_Shifts
    FOREIGN KEY (shift_id)
    REFERENCES Shifts(shift_id)
    ON DELETE CASCADE
);
GO

CREATE TABLE Assignments (

    shift_id INT PRIMARY KEY,

    employee_id INT NOT NULL,

    CONSTRAINT FK_Assignments_Shifts
    FOREIGN KEY (shift_id)
    REFERENCES Shifts(shift_id)
    ON DELETE CASCADE,

    CONSTRAINT FK_Assignments_Employees
    FOREIGN KEY (employee_id)
    REFERENCES Employees(employee_id)
    ON DELETE CASCADE
);
GO