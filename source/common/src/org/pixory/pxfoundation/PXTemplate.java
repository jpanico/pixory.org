//$Id: PXTemplate.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * very simple template engine that does straight variable substitution and
 * conditionals
 * 
 * conditionals cannot be nested
 */
public class PXTemplate extends Object
{
	private static final Log LOG = LogFactory.getLog( PXTemplate.class);
	
	private static final Pattern VARIABLE_REGEX = Pattern.compile("\\{([^}]*)\\}");
	
	private PXTemplate()
	{	
	}
	
	public static String substituteInTemplate(
		String template_,
		Map substitutionMap_) throws PXInvalidTemplateException
	{
		String substituteInTemplate = null;
		
		if( (template_ != null) && (substitutionMap_ != null))
		{
			Matcher matcher = VARIABLE_REGEX.matcher( template_);
			StringBuffer buffer = new StringBuffer();
			int lastScanIdx = 0;
			int openIfIdx = -1;
			String openIfVariable = null;
			
			while( matcher.find())
			{
				buffer.append( template_.substring(lastScanIdx, matcher.start()));			
				
				String variable = matcher.group();
				variable = StringUtils.strip(variable," {}");
				
				LOG.debug("variable: '" + variable + "'");
				
				if( variable.startsWith("if"))
				{
					if( openIfVariable != null)
					{
						String message = "nested ifs not allowed: {" + variable + "}";
						throw new PXInvalidTemplateException(message);
					}
					openIfVariable = PXStringUtility.removePrefix(variable, "if");
					openIfVariable = StringUtils.trim(openIfVariable);
					openIfIdx = buffer.length();
				}
				else if( variable.startsWith("endif"))
				{
					if( openIfVariable == null)
					{
						String message = "dangling endif: {" + variable +"}";
						throw new PXInvalidTemplateException(message);
					}
					
					variable = PXStringUtility.removePrefix(variable, "endif");
					variable = StringUtils.trim(variable);
					
					if (!openIfVariable.equals( variable))
					{
						String message = "if: {" + openIfVariable + "} and endif: {"
							+ variable + "} don't match";
						throw new PXInvalidTemplateException( message);
					}
					
					Object value = (Object)substitutionMap_.get(variable);
					if( value instanceof Boolean)
					{
						if( ! ((Boolean)value).booleanValue() )
						{
							buffer.delete(openIfIdx, buffer.length());
						}
					}
					else
					{
						String message = "expected Boolean value for conditional variable: "
							+ variable ;
						throw new PXInvalidTemplateException( message);
					}
					openIfVariable = null;
				}
				else
				{					
					Object value = (Object)substitutionMap_.get(variable);
					if( value != null)
					{
						buffer.append( value);
					}
				}
				
				lastScanIdx = matcher.end();
			}
			buffer.append( template_.substring(lastScanIdx, template_.length()));
			substituteInTemplate = buffer.toString();
		}
		return substituteInTemplate;
	}
}
