# MySQL Database Setup Guide for MediCare Plus
## Using XAMPP

This guide will help you set up the MySQL database for the MediCare Plus Patient Management System using XAMPP.

---

## Prerequisites

1. **XAMPP installed** on your system
   - Download from: https://www.apachefriends.org/
   - Install XAMPP (includes Apache, MySQL, PHP, phpMyAdmin)

---

## Step 1: Start XAMPP Services

1. **Open XAMPP Control Panel**
   - On Windows: Search for "XAMPP Control Panel" in Start Menu
   - On Mac: Open XAMPP application
   - On Linux: Run `sudo /opt/lampp/lampp start`

2. **Start MySQL Service**
   - Click the **"Start"** button next to MySQL
   - Wait until MySQL status shows as "Running" (green)
   - Default MySQL port: **3306**

3. **Start Apache (Optional - for phpMyAdmin)**
   - Click the **"Start"** button next to Apache
   - This allows you to access phpMyAdmin via browser

---

## Step 2: Access phpMyAdmin

1. **Open phpMyAdmin**
   - Open your web browser
   - Navigate to: `http://localhost/phpmyadmin`
   - Or: `http://127.0.0.1/phpmyadmin`

2. **Login (if prompted)**
   - Username: `root`
   - Password: (leave empty by default, or use the password you set during XAMPP installation)
   - Click "Go"

---

## Step 3: Create Database Using phpMyAdmin

### Method 1: Using SQL Import (Recommended)

1. **Click on "SQL" tab** in phpMyAdmin
2. **Copy the entire contents** of `database/schema.sql` file
3. **Paste into the SQL query box**
4. **Click "Go"** button
5. The database and all tables will be created automatically

### Method 2: Manual Creation

1. **Click "New"** in the left sidebar
2. **Database name**: Enter `medicareplus`
3. **Collation**: Select `utf8mb4_unicode_ci`
4. **Click "Create"**
5. **Select the `medicareplus` database** from left sidebar
6. **Click "Import" tab**
7. **Choose file**: Select `database/schema.sql`
8. **Click "Go"**

---

## Step 4: Verify Database Creation

1. **Check Database**
   - In phpMyAdmin left sidebar, you should see `medicareplus` database
   - Click on it to expand

2. **Verify Tables**
   You should see the following tables:
   - ✅ `users` - For login authentication
   - ✅ `patients` - Patient information
   - ✅ `doctors` - Doctor information
   - ✅ `appointments` - Appointment records
   - ✅ `notifications` - Notification records

3. **Check Default Admin User**
   - Click on `users` table
   - Click "Browse" tab
   - You should see one record:
     - Email: `admin@medicareplus.com`
     - Password: `admin123`
     - User Type: `ADMIN`

---

## Step 5: Configure Database Connection in Java Application

### Update Database Configuration

1. **Edit `src/main/java/com/medicareplus/config/DatabaseConfig.java`** (we'll create this)
2. **Update connection details** if needed:
   ```java
   private static final String DB_URL = "jdbc:mysql://localhost:3306/medicareplus";
   private static final String DB_USER = "root";
   private static final String DB_PASSWORD = ""; // Empty by default in XAMPP
   ```

---

## Step 6: Add MySQL JDBC Driver

1. **Download MySQL Connector/J**
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Or use Maven dependency (already in pom.xml)

2. **If using Maven**: The dependency is already included in `pom.xml`
   - Run: `mvn clean install` to download dependencies

3. **If not using Maven**: 
   - Download `mysql-connector-java-8.0.xx.jar`
   - Add to your project's classpath

---

## Database Connection Details

| Parameter | Value |
|-----------|-------|
| **Host** | `localhost` or `127.0.0.1` |
| **Port** | `3306` |
| **Database Name** | `medicareplus` |
| **Username** | `root` |
| **Password** | (empty by default) |

---

## Troubleshooting

### Issue: "Access denied for user 'root'@'localhost'"

**Solution:**
1. Open XAMPP Control Panel
2. Click "Config" next to MySQL
3. Select "my.ini" or "my.cnf"
4. Find `[mysqld]` section
5. Add or modify: `skip-grant-tables`
6. Restart MySQL service
7. Or reset MySQL root password using XAMPP

### Issue: "Can't connect to MySQL server"

**Solution:**
1. Check if MySQL is running in XAMPP Control Panel
2. Verify port 3306 is not used by another application
3. Check Windows Firewall settings
4. Restart MySQL service

### Issue: "Unknown database 'medicareplus'"

**Solution:**
1. Make sure you ran the SQL script to create the database
2. Check database name spelling
3. Verify you're connected to the correct MySQL server

### Issue: "Table doesn't exist"

**Solution:**
1. Make sure you imported the complete `schema.sql` file
2. Check if all tables were created in phpMyAdmin
3. Re-import the schema if needed

---

## Testing Database Connection

### Using phpMyAdmin:

1. Go to `http://localhost/phpmyadmin`
2. Select `medicareplus` database
3. Click on any table (e.g., `users`)
4. Click "Browse" to see data
5. Click "Insert" to add test data

### Using MySQL Command Line:

1. Open Command Prompt/Terminal
2. Navigate to XAMPP MySQL bin directory:
   ```bash
   cd C:\xampp\mysql\bin
   ```
3. Connect to MySQL:
   ```bash
   mysql -u root -p
   ```
   (Press Enter when asked for password)
4. Use database:
   ```sql
   USE medicareplus;
   ```
5. Show tables:
   ```sql
   SHOW TABLES;
   ```
6. View users:
   ```sql
   SELECT * FROM users;
   ```

---

## Database Backup

### Using phpMyAdmin:

1. Select `medicareplus` database
2. Click "Export" tab
3. Choose "Quick" or "Custom" export method
4. Click "Go" to download SQL file

### Using Command Line:

```bash
cd C:\xampp\mysql\bin
mysqldump -u root medicareplus > backup.sql
```

---

## Restore Database

### Using phpMyAdmin:

1. Select `medicareplus` database (or create new)
2. Click "Import" tab
3. Choose your backup SQL file
4. Click "Go"

### Using Command Line:

```bash
cd C:\xampp\mysql\bin
mysql -u root medicareplus < backup.sql
```

---

## Default Credentials

After setup, you can login with:

**Admin:**
- Email: `admin@medicareplus.com`
- Password: `admin123`

**Patient/Doctor:**
- Accounts are created when admin adds patients/doctors through the application

---

## Next Steps

1. ✅ Database is created and configured
2. ✅ Update Java application to use MySQL (see DatabaseConfig.java)
3. ✅ Test the application connection
4. ✅ Start using the application with persistent data storage

---

## Additional Resources

- **XAMPP Documentation**: https://www.apachefriends.org/docs/
- **MySQL Documentation**: https://dev.mysql.com/doc/
- **phpMyAdmin Guide**: https://www.phpmyadmin.net/docs/

---

**Note:** Remember to keep your MySQL password secure in production environments. The default empty password is only for development purposes.

---

**Last Updated:** 2024

