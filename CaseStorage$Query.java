package me.xcases;

import java.sql.Connection;
import java.sql.SQLException;

interface Query {
  void run(Connection paramConnection) throws SQLException;
}


/* Location:              C:\Users\4mmmd\Downloads\xCases-2.5.0.jar!\me\xcases\CaseStorage$Query.class
 * Java compiler version: 21 (65.0)
 * JD-Core Version:       1.1.3
 */