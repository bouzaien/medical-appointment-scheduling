package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil
{
   public static void setUsername (String username) {
      DBUtil.username = username ;
   }

   public static void setPassword (String password) {
      DBUtil.password = password ;
   }

   public static void setHost (String host) {
      DBUtil.host = host ;
   }

   public static void setNumPort (String numPort) {
      DBUtil.numPort = numPort ;
   }

   public static void setBase (String base) {
      DBUtil.base = base ;
   }

//  /etc/init.d/postgresql start/stop/restart pour gérer le serveur postgres
   // sudo service  postgresql stop|start|restart fonctionne aussi
   //
  // before you must create the database
  // sudo -i -u postgres
  // postgres@IRON-MEN:~$ psql
  // postgres=# DROP DATABASE soins ;
	// DROP DATABASE
	// postgres=# CREATE USER user;
	// CREATE ROLE
	// postgres=# CREATE DATABASE soins OWNER user;
	// CREATE DATABASE
	// postgres=# ALTER USER user WITH ENCRYPTED PASSWORD 'usr';
	// ALTER ROLE
	// postgres=# \q
  // then connect and fill it : psql -U user -d soins -f install_database_soins.sql -p 5432 -h 127.0.0.1
  // Connection parameters to DB
  // Defaults can be overridden with system properties (-Ddb.host=...) or environment
  // variables (DB_HOST=...), e.g. to point the app or the tests at another database.
  private static String username = setting ("db.user", "DB_USER", "user") ;
  private static String password = setting ("db.password", "DB_PASSWORD", "usr") ;
  private static String host     = setting ("db.host", "DB_HOST", "localhost") ;
  private static String numPort  = setting ("db.port", "DB_PORT", "5432") ;
  private static String base     = setting ("db.name", "DB_NAME", "soins") ;

  private static String setting (String property, String envVar, String defaultValue) {
    String v = System.getProperty (property) ;
    if (v == null || v.isEmpty ()) v = System.getenv (envVar) ;
    return (v == null || v.isEmpty ()) ? defaultValue : v ;
  }
  static
  {
    try
    {
      DriverManager.registerDriver(new org.postgresql.Driver());
    }
    catch (SQLException e)
    {
      e.printStackTrace();
    }
  }

  public static Connection getConnection() throws SQLException
  {
    return DriverManager.getConnection("jdbc:postgresql://" + host + ":" + numPort + "/" + base, username, password);
  }
}
