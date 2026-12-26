/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: ImageRotation.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel.types;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import java.util.Hashtable;

/**
 * Class ImageRotation.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class ImageRotation implements java.io.Serializable
{

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * The rotate_0 type
	 */
	public static final int ROTATE_0_TYPE = 0;

	/**
	 * The instance of the rotate_0 type
	 */
	public static final ImageRotation ROTATE_0 = new ImageRotation(
		ROTATE_0_TYPE,
		"rotate_0");

	/**
	 * The rotate_90 type
	 */
	public static final int ROTATE_90_TYPE = 1;

	/**
	 * The instance of the rotate_90 type
	 */
	public static final ImageRotation ROTATE_90 = new ImageRotation(
		ROTATE_90_TYPE,
		"rotate_90");

	/**
	 * The rotate_180 type
	 */
	public static final int ROTATE_180_TYPE = 2;

	/**
	 * The instance of the rotate_180 type
	 */
	public static final ImageRotation ROTATE_180 = new ImageRotation(
		ROTATE_180_TYPE,
		"rotate_180");

	/**
	 * The rotate_270 type
	 */
	public static final int ROTATE_270_TYPE = 3;

	/**
	 * The instance of the rotate_270 type
	 */
	public static final ImageRotation ROTATE_270 = new ImageRotation(
		ROTATE_270_TYPE,
		"rotate_270");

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

	private ImageRotation(int type, java.lang.String value)
	{
		super();
		this.type = type;
		this.stringValue = value;
	} //-- org.pixory.pxmodel.types.ImageRotation(int, java.lang.String)

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method enumerateReturns an enumeration of all possible instances of
	 * ImageRotation
	 */
	public static java.util.Enumeration enumerate()
	{
		return _memberTable.elements();
	} //-- java.util.Enumeration enumerate()

	/**
	 * Method getTypeReturns the type of this ImageRotation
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
		members.put( "rotate_0", ROTATE_0);
		members.put( "rotate_90", ROTATE_90);
		members.put( "rotate_180", ROTATE_180);
		members.put( "rotate_270", ROTATE_270);
		return members;
	} //-- java.util.Hashtable init()

	/**
	 * Method toStringReturns the String representation of this ImageRotation
	 */
	public java.lang.String toString()
	{
		return this.stringValue;
	} //-- java.lang.String toString()

	/**
	 * Method valueOfReturns a new ImageRotation based on the given String value.
	 * 
	 * @param string
	 */
	public static org.pixory.pxmodel.types.ImageRotation valueOf(
		java.lang.String string)
	{
		java.lang.Object obj = null;
		if (string != null)
			obj = _memberTable.get( string);
		if (obj == null)
		{
			String err = "'" + string + "' is not a valid ImageRotation";
			throw new IllegalArgumentException( err);
		}
		return (ImageRotation) obj;
	} //-- org.pixory.pxmodel.types.ImageRotation valueOf(java.lang.String)

}