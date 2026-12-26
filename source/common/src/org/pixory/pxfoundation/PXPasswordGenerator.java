// $Id: PXPasswordGenerator.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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

import java.util.Random;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * generates a lowercase password composed of a random sequence of alphanumeric
 * characters; the passwords are not meant to be pronounceable (that's a
 * possible future enhancement).
 */
public class PXPasswordGenerator extends Object
{
	private static final Log LOG = LogFactory.getLog( PXPasswordGenerator.class);

	private static final char[] CHARACTERS = {
		'0',
		'1',
		'2',
		'3',
		'4',
		'5',
		'6',
		'7',
		'8',
		'9',
		'a',
		'b',
		'c',
		'd',
		'e',
		'f',
		'g',
		'h',
		'i',
		'j',
		'k',
		'l',
		'm',
		'n',
		'o',
		'p',
		'q',
		'r',
		's',
		't',
		'u',
		'v',
		'w',
		'x',
		'y',
		'z' };

	private PXPasswordGenerator()
	{
	}

	public static String generate(byte length)
	{
		String generate = null;

		if (length > 0)
		{
			Random aRandom = new Random();
			StringBuffer aBuffer = new StringBuffer( length);
			for (int i = 0; i < length; i++)
			{
				int anIndex = (int) (aRandom.nextFloat() * CHARACTERS.length);
				aBuffer.append( CHARACTERS[anIndex]);
			}
			generate = aBuffer.toString();
		}
		return generate;
	}
}