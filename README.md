## Milestone 6: MySQL Database Setup

1. Make sure your MySQL server is running and create the database (`CREATE DATABASE vcrts;`), or run `vcrts.sql` from the project root:
   ```bash
   mysql -u root -p < vcrts.sql
   

2. In IntelliJ, right-click `lib/mysql-connector-j-26.10.0.jar` and click **Add as Library**.


3. Create `db.properties` in the project root (next to `src`) with your local credentials (do not commit this file):
   ```properties
   url=jdbc:mysql://localhost:3306/vcrts
   user=root
   password=YOUR_OWN_PASSWORD