// $Id: PXStringUtility.java,v 1.1 2004/11/23 03:47:02 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.

package org.pixory.pxfoundation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

public final class PXStringUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXStringUtility.class);

	public static final int STRING_NOT_FOUND = -1;

	private static final String NEWLINE_STRING = "\n";

	private PXStringUtility()
	{
	}

	/**
	 * 
	 * @return null if target.equals(prefix)
	 */
	public static String removePrefix(String target, String prefix)
	{
		String removePrefix = target;

		if ((target != null) && (prefix != null) && (target.startsWith( prefix)))
		{
			int aTargetLength = target.length();
			int aPrefixLength = prefix.length();

			if (!(aTargetLength == aPrefixLength))
			{
				removePrefix = target.substring( aPrefixLength, aTargetLength);
			}
			else
			{
				removePrefix = null;
			}
		}

		return removePrefix;
	}

	public static String[] tokens(String string, String separator)
	{
		String[] tokens = null;

		if ((string != null) && (separator != null))
		{
			StringTokenizer aTokenizer = new StringTokenizer( string, separator);

			tokens = new String[aTokenizer.countTokens()];
			for (int i = 0; aTokenizer.hasMoreTokens(); i++)
			{
				tokens[i] = aTokenizer.nextToken();
			}
		}
		return tokens;
	}

	public static List tokenList(String string, String separator)
	{
		List tokenList = null;

		if ((string != null) && (separator != null))
		{
			StringTokenizer aTokenizer = new StringTokenizer( string, separator);

			tokenList = new ArrayList( aTokenizer.countTokens());
			while (aTokenizer.hasMoreTokens())
			{
				tokenList.add( aTokenizer.nextToken());
			}
		}
		return tokenList;
	}

	public static String lastToken(String aString, String aSeparator)
	{
		String lastToken = null;

		if ((aString != null) && (aSeparator != null))
		{
			String[] tokens = PXStringUtility.tokens( aString, aSeparator);

			if (tokens != null)
			{
				lastToken = tokens[tokens.length - 1];
			}
		}

		return lastToken;
	}

	/**
	 * @param tokens
	 *           must contain Strings
	 */
	public static String stringByJoiningTokens(
		Collection tokens,
		String separator)
	{
		String stringByJoiningTokens = null;

		if ((tokens != null) && (tokens.size() > 0) && (separator != null))
		{
			StringBuffer aBuffer = new StringBuffer();
			Iterator aComponentIterator = tokens.iterator();
			while (aComponentIterator.hasNext())
			{
				String aComponent = (String) aComponentIterator.next();
				aBuffer.append( aComponent);
				if (aComponentIterator.hasNext())
				{
					aBuffer.append( separator);
				}
			}
			stringByJoiningTokens = aBuffer.toString();
		}
		return stringByJoiningTokens;
	}

	public static boolean contains(String[] strings, String target)
	{
		boolean contains = false;

		if ((strings != null) && (strings.length > 0))
		{
			for (int i = 0; i < strings.length; i++)
			{
				if (strings[i] != null)
				{
					if (strings[i].equals( target))
					{
						contains = true;
						break;
					}
				}
				else
				{
					if (target == null)
					{
						contains = true;
						break;
					}
				}
			}
		}

		return contains;
	}

	public static boolean isAlphaNumeric(String target)
	{
		boolean isAlphaNumeric = false;

		if ((target != null) && (target.length() > 0))
		{
			isAlphaNumeric = true;
			char[] someChars = target.toCharArray();
			for (int i = 0; i < someChars.length; i++)
			{
				if (!Character.isLetterOrDigit( someChars[i]))
				{
					isAlphaNumeric = false;
					break;
				}
			}
		}
		return isAlphaNumeric;
	}

	/**
	 * converts arbitrary Unicde String to US-ASCII only Chars by replacing any
	 * character that is not in Unicde "Basic Latin" block with '?'
	 */
	public static String toAscii(String target)
	{
		String toAscii = null;

		if (target != null)
		{
			StringBuffer aBuffer = new StringBuffer( target.length());
			char[] someChars = target.toCharArray();
			for (int i = 0; i < someChars.length; i++)
			{
				if (Character.UnicodeBlock.of( someChars[i]) == Character.UnicodeBlock.BASIC_LATIN)
				{
					aBuffer.append( someChars[i]);
				}
				else
				{
					aBuffer.append( toAscii( someChars[i]));
				}
			}
			toAscii = aBuffer.toString();
		}
		return toAscii;
	}

	/**
	 * replace an arbitrary Unicode character with its "nearest" ascii
	 * equivalent. Right now, just maps all non-ascii chars to '-' (dash)
	 */
	public static char toAscii(char character)
	{
		char toAscii = character;

		if (Character.UnicodeBlock.of( character) != Character.UnicodeBlock.BASIC_LATIN)
		{
			toAscii = '-';
		}

		return toAscii;
	}

	public static String getCharactersDescription(String target_)
	{
		String getCharactersDescription = null;

		if (target_ != null)
		{
			char[] characters = target_.toCharArray();
			StringBuffer descriptionBuffer = new StringBuffer(
				2 * characters.length);

			for (int i = 0; i < characters.length; i++)
			{
				descriptionBuffer.append( characters[i] + " ("
					+ Integer.toHexString( (int) characters[i]) + ")" + " ");
			}

			getCharactersDescription = descriptionBuffer.toString();
		}
		return getCharactersDescription;
	}

	public static String getElementsDescription(byte[] target_)
	{
		String getElementsDescription = null;

		if (target_ != null)
		{
			StringBuffer descriptionBuffer = new StringBuffer( 2 * target_.length);

			for (int i = 0; i < target_.length; i++)
			{
				descriptionBuffer.append( Integer.toHexString( (int) target_[i])
					+ " ");
			}

			getElementsDescription = descriptionBuffer.toString();
		}
		return getElementsDescription;
	}

	/**
	 * each char in the target_ String is converted into a single byte by
	 * performing the default 'narrowing conversion' of char->byte, resulting in
	 * a byte that contains the low 8 bits of the original char.
	 */
	public static byte[] getLowBytes(String target_)
	{
		byte[] getLowBytes = null;

		if (target_ != null)
		{
			char[] characters = target_.toCharArray();
			if ((characters != null) && (characters.length > 0))
			{
				getLowBytes = new byte[characters.length];
				for (int i = 0; i < characters.length; i++)
				{
					getLowBytes[i] = (byte) characters[i];
				}
			}
		}
		return getLowBytes;
	}
}