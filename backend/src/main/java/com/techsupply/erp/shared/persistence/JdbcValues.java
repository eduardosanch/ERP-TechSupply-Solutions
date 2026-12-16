package com.techsupply.erp.shared.persistence;
import java.nio.ByteBuffer;
import java.util.UUID;
/** Frontera JDBC: H2 puede devolver UUID binario en consultas nativas. */
public final class JdbcValues {
 private JdbcValues(){}
 public static UUID uuid(Object value){
  if(value instanceof UUID id)return id;
  if(value instanceof byte[] bytes && bytes.length==16){ByteBuffer b=ByteBuffer.wrap(bytes);return new UUID(b.getLong(),b.getLong());}
  return UUID.fromString(String.valueOf(value));
 }
}
