/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: PageSortOrdering.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel.types;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import java.util.Hashtable;

/**
 * Class PageSortOrdering.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class PageSortOrdering implements java.io.Serializable
{

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * The ascending type
	 */
	public static final int ASCENDING_TYPE = 0;

	/**
	 * The instance of the ascending type
	 */
	public static final PageSortOrdering ASCENDING = new PageSortOrdering(
		ASCENDING_TYPE,
		"ascending");

	/**
	 * The descending type
	 */
	public static final int DESCENDING_TYPE = 1;

	/**
	 * The instance of the descending type
	 */
	public static final PageSortOrdering DESCENDING = new PageSortOrdering(
		DESCENDING_TYPE,
		"descending");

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

	private PageSortOrdering(int type, java.lang.String value)
	{
		super();
		this.type = type;
		this.stringValue = value;
	} //-- org.pixory.pxmodel.types.PageSortOrdering(int, java.lang.String)

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method enumerateReturns an enumeration of all possible instances of
	 * PageSortOrdering
	 */
	public static java.util.Enumeration enumerate()
	{
		return _memberTable.elements();
	} //-- java.util.Enumeration enumerate()

	/**
	 * Method getTypeReturns the type of this PageSortOrdering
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
		members.put( "ascending", ASCENDING);
		members.put( "descending", DESCENDING);
		return members;
	} //-- java.util.Hashtable init()

	/**
	 * Method toStringReturns the String representation of this PageSortOrdering
	 */
	public java.lang.String toString()
	{
		return this.stringValue;
	} //-- java.lang.String toString()

	/**
	 * Method valueOfReturns a new PageSortOrdering based on the given String
	 * value.
	 * 
	 * @param string
	 */
	public static org.pixory.pxmodel.types.PageSortOrdering valueOf(
		java.lang.String string)
	{
		java.lang.Object obj = null;
		if (string != null)
			obj = _memberTable.get( string);
		if (obj == null)
		{
			String err = "'" + string + "' is not a valid PageSortOrdering";
			throw new IllegalArgumentException( err);
		}
		return (PageSortOrdering) obj;
	} //-- org.pixory.pxmodel.types.PageSortOrdering valueOf(java.lang.String)

}