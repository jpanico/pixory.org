/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: PhotoAlbum.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import java.util.ArrayList;

import org.exolab.castor.xml.Marshaller;
import org.exolab.castor.xml.Unmarshaller;

/**
 * Class PhotoAlbum.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class PhotoAlbum implements java.io.Serializable
{

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * Field _id
	 */
	private java.lang.String _id;

	/**
	 * Field _name
	 */
	private java.lang.String _name;

	/**
	 * Field _date
	 */
	private java.util.Date _date;

	/**
	 * Field _lastModified
	 */
	private java.util.Date _lastModified;

	/**
	 * Field _coverPhotoName
	 */
	private java.lang.String _coverPhotoName;

	/**
	 * Field _narrative
	 */
	private java.lang.String _narrative;

	/**
	 * Field _isPublic
	 */
	private java.lang.Boolean _isPublic;

	/**
	 * Field _shareMethod
	 */
	private java.lang.String _shareMethod;

	/**
	 * Field _autoOrdered
	 */
	private java.lang.Boolean _autoOrdered;

	/**
	 * Field _albumPageImageSize
	 */
	private java.lang.Integer _albumPageImageSize;

	/**
	 * Field _albumIndexImageSize
	 */
	private java.lang.Integer _albumIndexImageSize;

	/**
	 * Field _albumIndexNumRows
	 */
	private java.lang.Integer _albumIndexNumRows;

	/**
	 * Field _albumIndexNumColumns
	 */
	private java.lang.Integer _albumIndexNumColumns;

	/**
	 * Field _albumIndexDisplayPageNumbers
	 */
	private java.lang.Boolean _albumIndexDisplayPageNumbers;

	/**
	 * Field _defaultImageDateSource
	 */
	private org.pixory.pxmodel.types.ImageDateSource _defaultImageDateSource;

	/**
	 * Field _pageOrdering
	 */
	private org.pixory.pxmodel.types.PageOrdering _pageOrdering;

	/**
	 * Field _pageSortOrdering
	 */
	private org.pixory.pxmodel.types.PageSortOrdering _pageSortOrdering;

	/**
	 * Field _includeImageProperties
	 */
	private java.lang.Boolean _includeImageProperties;

	/**
	 * Field _includeImageMetadata
	 */
	private java.lang.Boolean _includeImageMetadata;

	/**
	 * Field _displayFilenames
	 */
	private java.lang.Boolean _displayFilenames;

	/**
	 * Field _photoList
	 */
	private java.util.ArrayList _photoList;

	//----------------/
	//- Constructors -/
	//----------------/

	public PhotoAlbum()
	{
		super();
		_photoList = new ArrayList();
	} //-- org.pixory.pxmodel.PhotoAlbum()

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method addPhoto
	 * 
	 * @param vPhoto
	 */
	public void addPhoto(org.pixory.pxmodel.Photo vPhoto)
		throws java.lang.IndexOutOfBoundsException
	{
		_photoList.add( vPhoto);
	} //-- void addPhoto(org.pixory.pxmodel.Photo)

	/**
	 * Method addPhoto
	 * 
	 * @param index
	 * @param vPhoto
	 */
	public void addPhoto(int index, org.pixory.pxmodel.Photo vPhoto)
		throws java.lang.IndexOutOfBoundsException
	{
		_photoList.add( index, vPhoto);
	} //-- void addPhoto(int, org.pixory.pxmodel.Photo)

	/**
	 * Method clearPhoto
	 */
	public void clearPhoto()
	{
		_photoList.clear();
	} //-- void clearPhoto()

	/**
	 * Method enumeratePhoto
	 */
	public java.util.Enumeration enumeratePhoto()
	{
		return new org.exolab.castor.util.IteratorEnumeration(
			_photoList.iterator());
	} //-- java.util.Enumeration enumeratePhoto()

	/**
	 * Method getAlbumIndexDisplayPageNumbersReturns the value of field
	 * 'albumIndexDisplayPageNumbers'.
	 * 
	 * @return the value of field 'albumIndexDisplayPageNumbers'.
	 */
	public java.lang.Boolean getAlbumIndexDisplayPageNumbers()
	{
		return this._albumIndexDisplayPageNumbers;
	} //-- java.lang.Boolean getAlbumIndexDisplayPageNumbers()

	/**
	 * Method getAlbumIndexImageSizeReturns the value of field
	 * 'albumIndexImageSize'.
	 * 
	 * @return the value of field 'albumIndexImageSize'.
	 */
	public java.lang.Integer getAlbumIndexImageSize()
	{
		return this._albumIndexImageSize;
	} //-- java.lang.Integer getAlbumIndexImageSize()

	/**
	 * Method getAlbumIndexNumColumnsReturns the value of field
	 * 'albumIndexNumColumns'.
	 * 
	 * @return the value of field 'albumIndexNumColumns'.
	 */
	public java.lang.Integer getAlbumIndexNumColumns()
	{
		return this._albumIndexNumColumns;
	} //-- java.lang.Integer getAlbumIndexNumColumns()

	/**
	 * Method getAlbumIndexNumRowsReturns the value of field 'albumIndexNumRows'.
	 * 
	 * @return the value of field 'albumIndexNumRows'.
	 */
	public java.lang.Integer getAlbumIndexNumRows()
	{
		return this._albumIndexNumRows;
	} //-- java.lang.Integer getAlbumIndexNumRows()

	/**
	 * Method getAlbumPageImageSizeReturns the value of field
	 * 'albumPageImageSize'.
	 * 
	 * @return the value of field 'albumPageImageSize'.
	 */
	public java.lang.Integer getAlbumPageImageSize()
	{
		return this._albumPageImageSize;
	} //-- java.lang.Integer getAlbumPageImageSize()

	/**
	 * Method getAutoOrderedReturns the value of field 'autoOrdered'.
	 * 
	 * @return the value of field 'autoOrdered'.
	 */
	public java.lang.Boolean getAutoOrdered()
	{
		return this._autoOrdered;
	} //-- java.lang.Boolean getAutoOrdered()

	/**
	 * Method getCoverPhotoNameReturns the value of field 'coverPhotoName'.
	 * 
	 * @return the value of field 'coverPhotoName'.
	 */
	public java.lang.String getCoverPhotoName()
	{
		return this._coverPhotoName;
	} //-- java.lang.String getCoverPhotoName()

	/**
	 * Method getDateReturns the value of field 'date'.
	 * 
	 * @return the value of field 'date'.
	 */
	public java.util.Date getDate()
	{
		return this._date;
	} //-- java.util.Date getDate()

	/**
	 * Method getDefaultImageDateSourceReturns the value of field
	 * 'defaultImageDateSource'.
	 * 
	 * @return the value of field 'defaultImageDateSource'.
	 */
	public org.pixory.pxmodel.types.ImageDateSource getDefaultImageDateSource()
	{
		return this._defaultImageDateSource;
	} //-- org.pixory.pxmodel.types.ImageDateSource getDefaultImageDateSource()

	/**
	 * Method getDisplayFilenamesReturns the value of field 'displayFilenames'.
	 * 
	 * @return the value of field 'displayFilenames'.
	 */
	public java.lang.Boolean getDisplayFilenames()
	{
		return this._displayFilenames;
	} //-- java.lang.Boolean getDisplayFilenames()

	/**
	 * Method getIdReturns the value of field 'id'.
	 * 
	 * @return the value of field 'id'.
	 */
	public java.lang.String getId()
	{
		return this._id;
	} //-- java.lang.String getId()

	/**
	 * Method getIncludeImageMetadataReturns the value of field
	 * 'includeImageMetadata'.
	 * 
	 * @return the value of field 'includeImageMetadata'.
	 */
	public java.lang.Boolean getIncludeImageMetadata()
	{
		return this._includeImageMetadata;
	} //-- java.lang.Boolean getIncludeImageMetadata()

	/**
	 * Method getIncludeImagePropertiesReturns the value of field
	 * 'includeImageProperties'.
	 * 
	 * @return the value of field 'includeImageProperties'.
	 */
	public java.lang.Boolean getIncludeImageProperties()
	{
		return this._includeImageProperties;
	} //-- java.lang.Boolean getIncludeImageProperties()

	/**
	 * Method getIsPublicReturns the value of field 'isPublic'.
	 * 
	 * @return the value of field 'isPublic'.
	 */
	public java.lang.Boolean getIsPublic()
	{
		return this._isPublic;
	} //-- java.lang.Boolean getIsPublic()

	/**
	 * Method getLastModifiedReturns the value of field 'lastModified'.
	 * 
	 * @return the value of field 'lastModified'.
	 */
	public java.util.Date getLastModified()
	{
		return this._lastModified;
	} //-- java.util.Date getLastModified()

	/**
	 * Method getNameReturns the value of field 'name'.
	 * 
	 * @return the value of field 'name'.
	 */
	public java.lang.String getName()
	{
		return this._name;
	} //-- java.lang.String getName()

	/**
	 * Method getNarrativeReturns the value of field 'narrative'.
	 * 
	 * @return the value of field 'narrative'.
	 */
	public java.lang.String getNarrative()
	{
		return this._narrative;
	} //-- java.lang.String getNarrative()

	/**
	 * Method getPageOrderingReturns the value of field 'pageOrdering'.
	 * 
	 * @return the value of field 'pageOrdering'.
	 */
	public org.pixory.pxmodel.types.PageOrdering getPageOrdering()
	{
		return this._pageOrdering;
	} //-- org.pixory.pxmodel.types.PageOrdering getPageOrdering()

	/**
	 * Method getPageSortOrderingReturns the value of field 'pageSortOrdering'.
	 * 
	 * @return the value of field 'pageSortOrdering'.
	 */
	public org.pixory.pxmodel.types.PageSortOrdering getPageSortOrdering()
	{
		return this._pageSortOrdering;
	} //-- org.pixory.pxmodel.types.PageSortOrdering getPageSortOrdering()

	/**
	 * Method getPhoto
	 * 
	 * @param index
	 */
	public org.pixory.pxmodel.Photo getPhoto(int index)
		throws java.lang.IndexOutOfBoundsException
	{
		//-- check bounds for index
		if ((index < 0) || (index > _photoList.size()))
		{
			throw new IndexOutOfBoundsException();
		}

		return (org.pixory.pxmodel.Photo) _photoList.get( index);
	} //-- org.pixory.pxmodel.Photo getPhoto(int)

	/**
	 * Method getPhoto
	 */
	public org.pixory.pxmodel.Photo[] getPhoto()
	{
		int size = _photoList.size();
		org.pixory.pxmodel.Photo[] mArray = new org.pixory.pxmodel.Photo[size];
		for (int index = 0; index < size; index++)
		{
			mArray[index] = (org.pixory.pxmodel.Photo) _photoList.get( index);
		}
		return mArray;
	} //-- org.pixory.pxmodel.Photo[] getPhoto()

	/**
	 * Method getPhotoCount
	 */
	public int getPhotoCount()
	{
		return _photoList.size();
	} //-- int getPhotoCount()

	/**
	 * Method getShareMethodReturns the value of field 'shareMethod'.
	 * 
	 * @return the value of field 'shareMethod'.
	 */
	public java.lang.String getShareMethod()
	{
		return this._shareMethod;
	} //-- java.lang.String getShareMethod()

	/**
	 * Method isValid
	 */
	public boolean isValid()
	{
		try
		{
			validate();
		}
		catch (org.exolab.castor.xml.ValidationException vex)
		{
			return false;
		}
		return true;
	} //-- boolean isValid()

	/**
	 * Method marshal
	 * 
	 * @param out
	 */
	public void marshal(java.io.Writer out)
		throws org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{

		Marshaller.marshal( this, out);
	} //-- void marshal(java.io.Writer)

	/**
	 * Method marshal
	 * 
	 * @param handler
	 */
	public void marshal(org.xml.sax.ContentHandler handler)
		throws java.io.IOException, org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{

		Marshaller.marshal( this, handler);
	} //-- void marshal(org.xml.sax.ContentHandler)

	/**
	 * Method removePhoto
	 * 
	 * @param vPhoto
	 */
	public boolean removePhoto(org.pixory.pxmodel.Photo vPhoto)
	{
		boolean removed = _photoList.remove( vPhoto);
		return removed;
	} //-- boolean removePhoto(org.pixory.pxmodel.Photo)

	/**
	 * Method setAlbumIndexDisplayPageNumbersSets the value of field
	 * 'albumIndexDisplayPageNumbers'.
	 * 
	 * @param albumIndexDisplayPageNumbers
	 *           the value of field 'albumIndexDisplayPageNumbers'.
	 */
	public void setAlbumIndexDisplayPageNumbers(
		java.lang.Boolean albumIndexDisplayPageNumbers)
	{
		this._albumIndexDisplayPageNumbers = albumIndexDisplayPageNumbers;
	} //-- void setAlbumIndexDisplayPageNumbers(java.lang.Boolean)

	/**
	 * Method setAlbumIndexImageSizeSets the value of field
	 * 'albumIndexImageSize'.
	 * 
	 * @param albumIndexImageSize
	 *           the value of field 'albumIndexImageSize'.
	 */
	public void setAlbumIndexImageSize(java.lang.Integer albumIndexImageSize)
	{
		this._albumIndexImageSize = albumIndexImageSize;
	} //-- void setAlbumIndexImageSize(java.lang.Integer)

	/**
	 * Method setAlbumIndexNumColumnsSets the value of field
	 * 'albumIndexNumColumns'.
	 * 
	 * @param albumIndexNumColumns
	 *           the value of field 'albumIndexNumColumns'.
	 */
	public void setAlbumIndexNumColumns(java.lang.Integer albumIndexNumColumns)
	{
		this._albumIndexNumColumns = albumIndexNumColumns;
	} //-- void setAlbumIndexNumColumns(java.lang.Integer)

	/**
	 * Method setAlbumIndexNumRowsSets the value of field 'albumIndexNumRows'.
	 * 
	 * @param albumIndexNumRows
	 *           the value of field 'albumIndexNumRows'.
	 */
	public void setAlbumIndexNumRows(java.lang.Integer albumIndexNumRows)
	{
		this._albumIndexNumRows = albumIndexNumRows;
	} //-- void setAlbumIndexNumRows(java.lang.Integer)

	/**
	 * Method setAlbumPageImageSizeSets the value of field 'albumPageImageSize'.
	 * 
	 * @param albumPageImageSize
	 *           the value of field 'albumPageImageSize'.
	 */
	public void setAlbumPageImageSize(java.lang.Integer albumPageImageSize)
	{
		this._albumPageImageSize = albumPageImageSize;
	} //-- void setAlbumPageImageSize(java.lang.Integer)

	/**
	 * Method setAutoOrderedSets the value of field 'autoOrdered'.
	 * 
	 * @param autoOrdered
	 *           the value of field 'autoOrdered'.
	 */
	public void setAutoOrdered(java.lang.Boolean autoOrdered)
	{
		this._autoOrdered = autoOrdered;
	} //-- void setAutoOrdered(java.lang.Boolean)

	/**
	 * Method setCoverPhotoNameSets the value of field 'coverPhotoName'.
	 * 
	 * @param coverPhotoName
	 *           the value of field 'coverPhotoName'.
	 */
	public void setCoverPhotoName(java.lang.String coverPhotoName)
	{
		this._coverPhotoName = coverPhotoName;
	} //-- void setCoverPhotoName(java.lang.String)

	/**
	 * Method setDateSets the value of field 'date'.
	 * 
	 * @param date
	 *           the value of field 'date'.
	 */
	public void setDate(java.util.Date date)
	{
		this._date = date;
	} //-- void setDate(java.util.Date)

	/**
	 * Method setDefaultImageDateSourceSets the value of field
	 * 'defaultImageDateSource'.
	 * 
	 * @param defaultImageDateSource
	 *           the value of field 'defaultImageDateSource'.
	 */
	public void setDefaultImageDateSource(
		org.pixory.pxmodel.types.ImageDateSource defaultImageDateSource)
	{
		this._defaultImageDateSource = defaultImageDateSource;
	} //-- void

	// setDefaultImageDateSource(org.pixory.pxmodel.types.ImageDateSource)

	/**
	 * Method setDisplayFilenamesSets the value of field 'displayFilenames'.
	 * 
	 * @param displayFilenames
	 *           the value of field 'displayFilenames'
	 */
	public void setDisplayFilenames(java.lang.Boolean displayFilenames)
	{
		this._displayFilenames = displayFilenames;
	} //-- void setDisplayFilenames(java.lang.Boolean)

	/**
	 * Method setIdSets the value of field 'id'.
	 * 
	 * @param id
	 *           the value of field 'id'.
	 */
	public void setId(java.lang.String id)
	{
		this._id = id;
	} //-- void setId(java.lang.String)

	/**
	 * Method setIncludeImageMetadataSets the value of field
	 * 'includeImageMetadata'.
	 * 
	 * @param includeImageMetadata
	 *           the value of field 'includeImageMetadata'.
	 */
	public void setIncludeImageMetadata(java.lang.Boolean includeImageMetadata)
	{
		this._includeImageMetadata = includeImageMetadata;
	} //-- void setIncludeImageMetadata(java.lang.Boolean)

	/**
	 * Method setIncludeImagePropertiesSets the value of field
	 * 'includeImageProperties'.
	 * 
	 * @param includeImageProperties
	 *           the value of field 'includeImageProperties'.
	 */
	public void setIncludeImageProperties(
		java.lang.Boolean includeImageProperties)
	{
		this._includeImageProperties = includeImageProperties;
	} //-- void setIncludeImageProperties(java.lang.Boolean)

	/**
	 * Method setIsPublicSets the value of field 'isPublic'.
	 * 
	 * @param isPublic
	 *           the value of field 'isPublic'.
	 */
	public void setIsPublic(java.lang.Boolean isPublic)
	{
		this._isPublic = isPublic;
	} //-- void setIsPublic(java.lang.Boolean)

	/**
	 * Method setLastModifiedSets the value of field 'lastModified'.
	 * 
	 * @param lastModified
	 *           the value of field 'lastModified'.
	 */
	public void setLastModified(java.util.Date lastModified)
	{
		this._lastModified = lastModified;
	} //-- void setLastModified(java.util.Date)

	/**
	 * Method setNameSets the value of field 'name'.
	 * 
	 * @param name
	 *           the value of field 'name'.
	 */
	public void setName(java.lang.String name)
	{
		this._name = name;
	} //-- void setName(java.lang.String)

	/**
	 * Method setNarrativeSets the value of field 'narrative'.
	 * 
	 * @param narrative
	 *           the value of field 'narrative'.
	 */
	public void setNarrative(java.lang.String narrative)
	{
		this._narrative = narrative;
	} //-- void setNarrative(java.lang.String)

	/**
	 * Method setPageOrderingSets the value of field 'pageOrdering'.
	 * 
	 * @param pageOrdering
	 *           the value of field 'pageOrdering'.
	 */
	public void setPageOrdering(
		org.pixory.pxmodel.types.PageOrdering pageOrdering)
	{
		this._pageOrdering = pageOrdering;
	} //-- void setPageOrdering(org.pixory.pxmodel.types.PageOrdering)

	/**
	 * Method setPageSortOrderingSets the value of field 'pageSortOrdering'.
	 * 
	 * @param pageSortOrdering
	 *           the value of field 'pageSortOrdering'
	 */
	public void setPageSortOrdering(
		org.pixory.pxmodel.types.PageSortOrdering pageSortOrdering)
	{
		this._pageSortOrdering = pageSortOrdering;
	} //-- void setPageSortOrdering(org.pixory.pxmodel.types.PageSortOrdering)

	/**
	 * Method setPhoto
	 * 
	 * @param index
	 * @param vPhoto
	 */
	public void setPhoto(int index, org.pixory.pxmodel.Photo vPhoto)
		throws java.lang.IndexOutOfBoundsException
	{
		//-- check bounds for index
		if ((index < 0) || (index > _photoList.size()))
		{
			throw new IndexOutOfBoundsException();
		}
		_photoList.set( index, vPhoto);
	} //-- void setPhoto(int, org.pixory.pxmodel.Photo)

	/**
	 * Method setPhoto
	 * 
	 * @param photoArray
	 */
	public void setPhoto(org.pixory.pxmodel.Photo[] photoArray)
	{
		//-- copy array
		_photoList.clear();
		for (int i = 0; i < photoArray.length; i++)
		{
			_photoList.add( photoArray[i]);
		}
	} //-- void setPhoto(org.pixory.pxmodel.Photo)

	/**
	 * Method setShareMethodSets the value of field 'shareMethod'.
	 * 
	 * @param shareMethod
	 *           the value of field 'shareMethod'.
	 */
	public void setShareMethod(java.lang.String shareMethod)
	{
		this._shareMethod = shareMethod;
	} //-- void setShareMethod(java.lang.String)

	/**
	 * Method unmarshal
	 * 
	 * @param reader
	 */
	public static org.pixory.pxmodel.PhotoAlbum unmarshal(java.io.Reader reader)
		throws org.exolab.castor.xml.MarshalException,
		org.exolab.castor.xml.ValidationException
	{
		return (org.pixory.pxmodel.PhotoAlbum) Unmarshaller.unmarshal(
			org.pixory.pxmodel.PhotoAlbum.class,
			reader);
	} //-- org.pixory.pxmodel.PhotoAlbum unmarshal(java.io.Reader)

	/**
	 * Method validate
	 */
	public void validate() throws org.exolab.castor.xml.ValidationException
	{
		org.exolab.castor.xml.Validator validator = new org.exolab.castor.xml.Validator();
		validator.validate( this);
	} //-- void validate()

}