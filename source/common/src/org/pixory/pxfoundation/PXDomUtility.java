// $Id: PXDomUtility.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class PXDomUtility extends Object
{
	private static final Log LOG = LogFactory.getLog( PXDomUtility.class);

	private PXDomUtility()
	{
	}

	/** @return the first descendent Element matching tagname */
	public static Element getElementByTagName(
		Element targetElement,
		String tagname)
	{
		Element getElementByTagName = null;
		if ((targetElement != null) && (tagname != null))
		{
			NodeList someElements = targetElement.getElementsByTagName( tagname);
			if ((someElements != null) && (someElements.getLength() > 0))
			{
				getElementByTagName = (Element) someElements.item( 0);
			}
		}
		return getElementByTagName;
	}

	/**
	 * The target Node must be an Element type node. does not recurse-- only
	 * returns immediate children
	 */
	public static List getChildrenElementsWithAttributes(
		Node targetNode,
		Map attributeMap)
	{
		List getChildren = null;
		if (targetNode != null)
		{
			if (targetNode.getNodeType() == Node.ELEMENT_NODE)
			{
				NodeList someChildren = targetNode.getChildNodes();
				for (int i = 0; i < someChildren.getLength(); i++)
				{
					Node aNode = someChildren.item( i);
					if (matchesAttributes( aNode, attributeMap))
					{
						if (getChildren == null)
						{
							getChildren = new ArrayList();
						}
						getChildren.add( aNode);
					}
				}
			}
			else
			{
				String aMessage = "getChildrenElementsWithAttributes only accepts() "
					+ "Nodes of type Node.ELEMENT_NODE";
				throw new IllegalArgumentException( aMessage);
			}
		}
		return getChildren;
	}

	/**
	 * The target Node must be an Element type node.
	 */
	public static boolean matchesAttributes(Node targetNode, Map attributeMap)
	{
		boolean matchesAttributes = false;

		if (targetNode != null)
		{
			Map someTargetAttributes = getAttributes( targetNode);
			if (someTargetAttributes != null)
			{
				if ((attributeMap != null)
					&& (attributeMap.equals( someTargetAttributes)))
				{
					matchesAttributes = true;
				}
			}
			else
			{
				if ((attributeMap == null) || (attributeMap.isEmpty()))
				{
					matchesAttributes = true;
				}
			}
		}

		return matchesAttributes;
	}

	/**
	 * The target Node must be an Element type node.
	 * 
	 * @return Map where keys are attribute names and values are attribute String
	 *         values
	 */
	public static Map getAttributes(Node targetNode)
	{
		Map getAttributes = null;
		if (targetNode != null)
		{
			if (targetNode.getNodeType() == Node.ELEMENT_NODE)
			{
				NamedNodeMap someAttributes = targetNode.getAttributes();
				if ((someAttributes != null) && (someAttributes.getLength() > 0))
				{
					getAttributes = new HashMap( someAttributes.getLength());
					for (int i = 0; i < someAttributes.getLength(); i++)
					{
						Node anAttributeNode = someAttributes.item( i);
						getAttributes.put(
							anAttributeNode.getNodeName(),
							anAttributeNode.getNodeValue());
					}
				}
			}
			else
			{
				String aMessage = "getAttributes only accepts() "
					+ "Nodes of type Node.ELEMENT_NODE";
				throw new IllegalArgumentException( aMessage);
			}
		}
		return getAttributes;
	}

	//---------------------------------------------------------------------------||
	// Written 17 February 2000 by Doug Tidwell. ||
	//---------------------------------------------------------------------------||
	public static void printDOMTree(Node node, PrintWriter out)
	{
		int type = node.getNodeType();

		switch (type)
		{
			// print the document element
			case Node.DOCUMENT_NODE:
			{
				printDOMTree( ((Document) node).getDocumentElement(), out);
				break;
			}

			// print element with attributes
			case Node.ELEMENT_NODE:
			{
				out.print( "<");
				out.print( node.getNodeName());
				NamedNodeMap attrs = node.getAttributes();
				for (int i = 0; i < attrs.getLength(); i++)
				{
					Node attr = attrs.item( i);
					out.print( " " + attr.getNodeName() + "=\""
						+ attr.getNodeValue() + "\"");
				}
				out.print( ">");

				NodeList children = node.getChildNodes();
				if (children != null)
				{
					int len = children.getLength();
					for (int i = 0; i < len; i++)
						printDOMTree( children.item( i), out);
				}

				break;
			}

			// handle entity reference nodes
			case Node.ENTITY_REFERENCE_NODE:
			{
				out.print( "&");
				out.print( node.getNodeName());
				out.print( ";");
				break;
			}

			// print cdata sections
			case Node.CDATA_SECTION_NODE:
			{
				out.print( "<![CDATA[");
				out.print( node.getNodeValue());
				out.print( "]]>");
				break;
			}

			// print text
			case Node.TEXT_NODE:
			{
				out.print( node.getNodeValue());
				break;
			}

			// print processing instruction
			case Node.PROCESSING_INSTRUCTION_NODE:
			{
				out.print( "<?");
				out.print( node.getNodeName());
				String data = node.getNodeValue();
				{
					out.print( " ");
					out.print( data);
				}
				out.print( "?>");
				break;
			}
		}

		if (type == Node.ELEMENT_NODE)
		{
			out.print( "</");
			out.print( node.getNodeName());
			out.print( '>');
		}
	} // printDOMTree(Node, PrintWriter)

}