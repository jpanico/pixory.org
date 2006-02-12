package org.pixory.pxmodel;

import java.io.Serializable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import org.hibernate.HibernateException;
import org.hibernate.usertype.UserType;

/**
 * Custom Hibernate mapping type for the PXAttributeType enumeration.
 * It will map the enumeration to an integer value.
 * 
 * @author Ronald Pulleman
 */
public class PXAttributeUserType implements UserType {

	private static final int[] SQL_TYPES = {Types.INTEGER};
	public int[] sqlTypes() {
		return SQL_TYPES;
	}

	public Class returnedClass() {
		return PXAttributeType.class;
	}

	public boolean equals(Object x, Object y) throws HibernateException {
		return x==y;
	}

	public int hashCode(Object value) throws HibernateException {
		return value.hashCode();
	}

	public Object nullSafeGet(ResultSet resultSet, String[] names, Object owner)
			throws HibernateException, SQLException {
        int enumValue = resultSet.getInt(names[0]);
        
        return PXAttributeType.fromInt(enumValue);
	}

	public void nullSafeSet(PreparedStatement stmt, Object value, int index)
			throws HibernateException, SQLException {
        PXAttributeType enumValue = (PXAttributeType) value;
        stmt.setInt(index, enumValue.toInt());
	}

	public Object deepCopy(Object value) throws HibernateException {
	    return value;
	}

	public boolean isMutable() {
		return false;
	}

	public Serializable disassemble(Object value) throws HibernateException {
		return (Serializable) value;
	}

	public Object assemble(Serializable state, Object owner)
			throws HibernateException {
		  return state;
	}

	public Object replace(Object original, Object arg1, Object arg2)
			throws HibernateException {
		return original;
	}
}
