// $Id: PXUUIDHexGenerator.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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
package org.pixory.pxfoundation;

/**
 * N.B. this is stolen directly from Hibernate
 * 
 * <br>
 * A <tt>UUIDGenerator</tt> that returns a string of length 32, This string
 * will consist of only hex digits. Optionally, the string may be generated with
 * seperators between each component of the UUID.
 *  
 */

public class PXUUIDHexGenerator extends PXUUIDGenerator
{
	private static final PXUUIDHexGenerator DEFAULT_GENERATOR = new PXUUIDHexGenerator();

	private final String sep;

	public PXUUIDHexGenerator()
	{
		super();
		sep = "";
	}

	public PXUUIDHexGenerator(String sep)
	{
		super();
		this.sep = sep;
	}

	public static PXUUIDHexGenerator getDefaultGenerator()
	{
		return DEFAULT_GENERATOR;
	}

	protected String format(int intval)
	{
		String formatted = Integer.toHexString( intval);
		StringBuffer buf = new StringBuffer( "00000000");
		buf.replace( 8 - formatted.length(), 8, formatted);

		return buf.toString();
	}

	protected String format(short shortval)
	{
		String formatted = Integer.toHexString( shortval);
		StringBuffer buf = new StringBuffer( "0000");
		buf.replace( 4 - formatted.length(), 4, formatted);
		return buf.toString();
	}

	public String generate()
	{
		return new StringBuffer( 36).append( format( getIP())).append( sep).append(
			format( getJVM())).append( sep).append( format( getHiTime())).append(
			sep).append( format( getLoTime())).append( sep).append(
			format( getCount())).toString();
	}

}