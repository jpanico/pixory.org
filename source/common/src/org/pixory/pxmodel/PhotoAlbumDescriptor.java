/*
 * This class was automatically generated with 
 * <a href="http://www.castor.org">Castor 0.9.4.3</a>, using an XML
 * Schema.
 * $Id: PhotoAlbumDescriptor.java,v 1.3 2004/11/17 21:52:22 jpanico Exp $
 */

package org.pixory.pxmodel;

//---------------------------------/
//- Imported classes and packages -/
//---------------------------------/

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.exolab.castor.xml.validators.BooleanValidator;
import org.exolab.castor.xml.validators.IntegerValidator;
import org.exolab.castor.xml.validators.StringValidator;

/**
 * Class PhotoAlbumDescriptor.
 * 
 * @version $Revision: 1.3 $ $Date: 2004/11/17 21:52:22 $
 */
public class PhotoAlbumDescriptor
	extends
	org.exolab.castor.xml.util.XMLClassDescriptorImpl
{
	private static final Log LOG = LogFactory.getLog( PhotoAlbumDescriptor.class);

	//--------------------------/
	//- Class/Member Variables -/
	//--------------------------/

	/**
	 * Field nsPrefix
	 */
	private java.lang.String nsPrefix;

	/**
	 * Field nsURI
	 */
	private java.lang.String nsURI;

	/**
	 * Field xmlName
	 */
	private java.lang.String xmlName;

	/**
	 * Field identity
	 */
	private org.exolab.castor.xml.XMLFieldDescriptor identity;

	//----------------/
	//- Constructors -/
	//----------------/

	public PhotoAlbumDescriptor()
	{
		super();
		xmlName = "PhotoAlbum";

		//-- set grouping compositor
		setCompositorAsSequence();
		org.exolab.castor.xml.util.XMLFieldDescriptorImpl desc = null;
		org.exolab.castor.xml.XMLFieldHandler handler = null;
		org.exolab.castor.xml.FieldValidator fieldValidator = null;
		//-- initialize attribute descriptors

		//-- initialize element descriptors

		//-- _id
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_id",
			"id",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getId();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setId( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _id
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _name
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_name",
			"name",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getName();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setName( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _name
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _date
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.util.Date.class,
			"_date",
			"date",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getDate();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setDate( (java.util.Date) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return new java.util.Date();
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.DateFieldHandler(
			handler));
		desc.setImmutable( true);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _date
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _lastModified
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.util.Date.class,
			"_lastModified",
			"lastModified",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getLastModified();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setLastModified( (java.util.Date) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return new java.util.Date();
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.DateFieldHandler(
			handler));
		desc.setImmutable( true);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _lastModified
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _coverPhotoName
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_coverPhotoName",
			"coverPhotoName",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getCoverPhotoName();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setCoverPhotoName( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _coverPhotoName
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _narrative
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_narrative",
			"narrative",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getNarrative();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setNarrative( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _narrative
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _isPublic
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_isPublic",
			"isPublic",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getIsPublic();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setIsPublic( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _isPublic
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _shareMethod
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.String.class,
			"_shareMethod",
			"shareMethod",
			org.exolab.castor.xml.NodeType.Element);
		desc.setImmutable( true);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getShareMethod();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setShareMethod( (java.lang.String) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _shareMethod
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			StringValidator typeValidator = new StringValidator();
			typeValidator.setWhiteSpace( "preserve");
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _autoOrdered
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_autoOrdered",
			"autoOrdered",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAutoOrdered();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAutoOrdered( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _autoOrdered
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _albumPageImageSize
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Integer.class,
			"_albumPageImageSize",
			"albumPageImageSize",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAlbumPageImageSize();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAlbumPageImageSize( (java.lang.Integer) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _albumPageImageSize
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			IntegerValidator typeValidator = new IntegerValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _albumIndexImageSize
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Integer.class,
			"_albumIndexImageSize",
			"albumIndexImageSize",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAlbumIndexImageSize();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAlbumIndexImageSize( (java.lang.Integer) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _albumIndexImageSize
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			IntegerValidator typeValidator = new IntegerValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _albumIndexNumRows
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Integer.class,
			"_albumIndexNumRows",
			"albumIndexNumRows",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAlbumIndexNumRows();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAlbumIndexNumRows( (java.lang.Integer) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _albumIndexNumRows
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			IntegerValidator typeValidator = new IntegerValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _albumIndexNumColumns
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Integer.class,
			"_albumIndexNumColumns",
			"albumIndexNumColumns",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAlbumIndexNumColumns();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAlbumIndexNumColumns( (java.lang.Integer) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _albumIndexNumColumns
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			IntegerValidator typeValidator = new IntegerValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _albumIndexDisplayPageNumbers
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_albumIndexDisplayPageNumbers",
			"albumIndexDisplayPageNumbers",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getAlbumIndexDisplayPageNumbers();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setAlbumIndexDisplayPageNumbers( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _albumIndexDisplayPageNumbers
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _defaultImageDateSource
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			org.pixory.pxmodel.types.ImageDateSource.class,
			"_defaultImageDateSource",
			"defaultImageDateSource",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getDefaultImageDateSource();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setDefaultImageDateSource( (org.pixory.pxmodel.types.ImageDateSource) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.EnumFieldHandler(
			org.pixory.pxmodel.types.ImageDateSource.class,
			handler));
		desc.setImmutable( true);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _defaultImageDateSource
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _pageOrdering
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			org.pixory.pxmodel.types.PageOrdering.class,
			"_pageOrdering",
			"pageOrdering",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getPageOrdering();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setPageOrdering( (org.pixory.pxmodel.types.PageOrdering) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.EnumFieldHandler(
			org.pixory.pxmodel.types.PageOrdering.class,
			handler));
		desc.setImmutable( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _pageOrdering
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _pageSortOrdering
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			org.pixory.pxmodel.types.PageSortOrdering.class,
			"_pageSortOrdering",
			"pageSortOrdering",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getPageSortOrdering();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setPageSortOrdering( (org.pixory.pxmodel.types.PageSortOrdering) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( new org.exolab.castor.xml.handlers.EnumFieldHandler(
			org.pixory.pxmodel.types.PageSortOrdering.class,
			handler));
		desc.setImmutable( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _pageSortOrdering
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
		//-- _includeImageProperties
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_includeImageProperties",
			"includeImageProperties",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getIncludeImageProperties();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setIncludeImageProperties( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _includeImageProperties
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _includeImageMetadata
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_includeImageMetadata",
			"includeImageMetadata",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getIncludeImageMetadata();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setIncludeImageMetadata( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setRequired( true);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _includeImageMetadata
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 1);
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _displayFilenames
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			java.lang.Boolean.class,
			"_displayFilenames",
			"displayFilenames",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getDisplayFilenames();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.setDisplayFilenames( (java.lang.Boolean) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return null;
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( false);
		addFieldDescriptor( desc);

		//-- validation code for: _displayFilenames
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		{ //-- local scope
			BooleanValidator typeValidator = new BooleanValidator();
			fieldValidator.setValidator( typeValidator);
		}
		desc.setValidator( fieldValidator);
		//-- _photoList
		desc = new org.exolab.castor.xml.util.XMLFieldDescriptorImpl(
			org.pixory.pxmodel.Photo.class,
			"_photoList",
			"Photo",
			org.exolab.castor.xml.NodeType.Element);
		handler = (new org.exolab.castor.xml.XMLFieldHandler()
		{
			public java.lang.Object getValue(java.lang.Object object)
				throws IllegalStateException
			{
				PhotoAlbum target = (PhotoAlbum) object;
				return target.getPhoto();
			}

			public void setValue(java.lang.Object object, java.lang.Object value)
				throws IllegalStateException, IllegalArgumentException
			{
				try
				{
					PhotoAlbum target = (PhotoAlbum) object;
					target.addPhoto( (org.pixory.pxmodel.Photo) value);
				}
				catch (java.lang.Exception ex)
				{
					throw new IllegalStateException( ex.toString());
				}
			}

			public java.lang.Object newInstance(java.lang.Object parent)
			{
				return new PXPhoto();
			}
		});
		desc.setHandler( handler);
		desc.setMultivalued( true);
		addFieldDescriptor( desc);

		//-- validation code for: _photoList
		fieldValidator = new org.exolab.castor.xml.FieldValidator();
		fieldValidator.setMinOccurs( 0);
		{ //-- local scope
		}
		desc.setValidator( fieldValidator);
	} //-- org.pixory.pxmodel.PhotoAlbumDescriptor()

	//-----------/
	//- Methods -/
	//-----------/

	/**
	 * Method getAccessMode
	 */
	public org.exolab.castor.mapping.AccessMode getAccessMode()
	{
		return null;
	} //-- org.exolab.castor.mapping.AccessMode getAccessMode()

	/**
	 * Method getExtends
	 */
	public org.exolab.castor.mapping.ClassDescriptor getExtends()
	{
		return null;
	} //-- org.exolab.castor.mapping.ClassDescriptor getExtends()

	/**
	 * Method getIdentity
	 */
	public org.exolab.castor.mapping.FieldDescriptor getIdentity()
	{
		return identity;
	} //-- org.exolab.castor.mapping.FieldDescriptor getIdentity()

	/**
	 * Method getJavaClass
	 */
	public java.lang.Class getJavaClass()
	{
		return org.pixory.pxmodel.PhotoAlbum.class;
	} //-- java.lang.Class getJavaClass()

	/**
	 * Method getNameSpacePrefix
	 */
	public java.lang.String getNameSpacePrefix()
	{
		return nsPrefix;
	} //-- java.lang.String getNameSpacePrefix()

	/**
	 * Method getNameSpaceURI
	 */
	public java.lang.String getNameSpaceURI()
	{
		return nsURI;
	} //-- java.lang.String getNameSpaceURI()

	/**
	 * Method getValidator
	 */
	public org.exolab.castor.xml.TypeValidator getValidator()
	{
		return this;
	} //-- org.exolab.castor.xml.TypeValidator getValidator()

	/**
	 * Method getXMLName
	 */
	public java.lang.String getXMLName()
	{
		return xmlName;
	} //-- java.lang.String getXMLName()

}