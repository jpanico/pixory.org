// $Id: PXAttributeType.java,v 1.3 2006/02/12 19:26:17 tsapul Exp $
//
// Pixory - the personal image server
// Copyright 2004-2005 Joe Panico
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License, version 2, as 
// published by the Free Software Foundation.
//
// This program is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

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
