/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: PageOrdering.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel.types;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import java.util.Hashtable;

/**
 * Class PageOrdering.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class PageOrdering implements java.io.Serializable
{

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * The filename type
	 */
	public static final int FILENAME_TYPE = 0;

	/**
	 * The instance of the filename type
	 */
	public static final PageOrdering FILENAME = new PageOrdering(
		FILENAME_TYPE,
		"filename");

	/**
	 * The imageDate type
	 */
	public static final int IMAGEDATE_TYPE = 1;

	/**
	 * The instance of the imageDate type
	 */
	public static final PageOrdering IMAGEDATE = new PageOrdering(
		IMAGEDATE_TYPE,
		"imageDate");

	/**
	 * Field _memberTable
	 */
	private static java.util.Hashtable _memberTable = init();

	/**
	 * Field type
	 */
	private int type = -1;

	/**
	 * Field stringValue
	 */
	private java.lang.String stringValue = null;

	//----------------/
	//- Constructors -/
	//----------------/

	private PageOrdering(int type, java.lang.String value)
	{
		super();
		this.type = type;
		this.stringValue = value;
	} //-- org.pixory.pxmodel.types.PageOrdering(int, java.lang.String)

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method enumerateReturns an enumeration of all possible instances of
	 * PageOrdering
	 */
	public static java.util.Enumeration enumerate()
	{
		return _memberTable.elements();
	} //-- java.util.Enumeration enumerate()

	/**
	 * Method getTypeReturns the type of this PageOrdering
	 */
	public int getType()
	{
		return this.type;
	} //-- int getType()

	/**
	 * Method init
	 */
	private static java.util.Hashtable init()
	{
		Hashtable members = new Hashtable();
		members.put( "filename", FILENAME);
		members.put( "imageDate", IMAGEDATE);
		return members;
	} //-- java.util.Hashtable init()

	/**
	 * Method toStringReturns the String representation of this PageOrdering
	 */
	public java.lang.String toString()
	{
		return this.stringValue;
	} //-- java.lang.String toString()

	/**
	 * Method valueOfReturns a new PageOrdering based on the given String value.
	 * 
	 * @param string
	 */
	public static org.pixory.pxmodel.types.PageOrdering valueOf(
		java.lang.String string)
	{
		java.lang.Object obj = null;
		if (string != null)
			obj = _memberTable.get( string);
		if (obj == null)
		{
			String err = "'" + string + "' is not a valid PageOrdering";
			throw new IllegalArgumentException( err);
		}
		return (PageOrdering) obj;
	} //-- org.pixory.pxmodel.types.PageOrdering valueOf(java.lang.String)

}