//$Id: PXSubject.java,v 1.5 2005/02/05 02:29:41 jpanico Exp $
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

package org.pixory.pxapplication;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXMethodNotImplementedException;
import org.pixory.pxfoundation.PXObjectUtility;
import org.pixory.pxfoundation.PXStringBundle;
import org.pixory.pxmodel.PXFileFilters;
import org.pixory.pxmodel.PXGroup;
import org.pixory.pxmodel.PXPerson;

import java.io.Serializable;
import java.util.*;

public abstract class PXSubject implements Serializable
{
    public static final Area PHOTO_AREA = new Area( "photos");
    public static final Area CONTACT_AREA = new Area( "contacts");
    public static final Area SHARING_AREA = new Area( "sharing");
    public static final Area CONFIGURE_AREA = new Area( "configure");
    public static final Area LOGOUT_AREA = new Area( "logout");

    public static final Area[] AREAS = {
        PHOTO_AREA,
        CONTACT_AREA,
        SHARING_AREA,
        CONFIGURE_AREA,
        LOGOUT_AREA };

    public static final Section PHOTO_BYALBUM_SECTION = new ByAlbumSection(
        PHOTO_AREA,
        "byalbum");

    public static final Section CONTACT_INDIVIDUAL_SECTION = new Section(
        CONTACT_AREA,
        "individuals");

    public static final Section CONTACT_GROUP_SECTION = new Section(
        CONTACT_AREA,
        "groups");

    public static final Section SHARING_SHARING_SECTION = new Section(
        SHARING_AREA,
        "sharing");

    public static final Section CONFIGURE_BASIC_SECTION = new Section(
        CONFIGURE_AREA,
        "basic");
    public static final Section CONFIGURE_ADVANCED_SECTION = new Section(
        CONFIGURE_AREA,
        "advanced");
    public static final Section CONFIGURE_ALBUM_PROPERTIES_SECTION = new Section(
        CONFIGURE_AREA,
        "album-properties");

    public static final Section LOGOUT_LOGOUT_SECTION = new Section(
        LOGOUT_AREA,
        "logout");

    /**
     * pages accessible to  FolderSubject
     */
    private static final String[] FOLDER_PAGES = { "AlbumBrowser" };

    /**
     * pages accessible to the AlbumSubject
     */
    private static final String[] ALBUM_PAGES = {
        "Lightbox",
        "AlbumAttributesEditor",
        "AlbumFlowEditor",
        "AlbumSharingEditor",
        "AlbumCoverEditor",
        "AlbumInvitor",
        "AlbumTransfer" };

    /**
     * pages accessible to the ImageSubject
     */
    private static final String[] IMAGE_PAGES = {
        "AlbumPageEditor",
        "PhotoInfoEditor" };

    /**
     * pages accessible to the INDIVIDUALS_SUBJECT
     */
    private static final String[] INDIVIDUALS_PAGES = { "IndividualListEditor" };

    /**
     * pages accessible to the INDIVIDUAL_SUBJECT
     */
    private static final String[] INDIVIDUAL_PAGES = {
        "IndividualInfoEditor",
        "Memberships",
        "IdentityShares" };

    /**
     * pages accessible to the GROUPS_SUBJECT
     */
    private static final String[] GROUPS_PAGES = { "GroupListEditor" };

    /**
     * pages accessible to the INDIVIDUAL_SUBJECT
     */
    private static final String[] GROUP_PAGES = {
        "GroupInfoEditor",
        "Memberships",
        "IdentityShares" };

    /**
     * pages accessible to the SHARING_SUBJECT
     */
    private static final String[] SHARING_PAGES = { "Sharing" };

    /**
     * pages accessible to the BASIC_CONFIGURATION_SUBJECT
     */
    private static final String[] BASIC_CONFIGURATION_PAGES = { "BasicConfiguration" };

    /**
     * pages accessible to the ADVANCED_CONFIGURATION_SUBJECT
     */
    private static final String[] ADVANCED_CONFIGURATION_PAGES = { "AdvancedConfiguration" };

    /**
     * pages accessible to the ADVANCED_CONFIGURATION_SUBJECT
     */
    private static final String[] ALBUM_PROPERTIES_LIST_PAGES = { "AlbumPropertiesListEditor" };

    /**
     * pages accessible to the LOGOUT_SUBJECT
     */
    private static final String[] LOGOUT_PAGES = { "Logout" };


    public static final PXSubject INDIVIDUALS_SUBJECT = new StaticSubject(
        CONTACT_INDIVIDUAL_SECTION,
        "individuals",
        INDIVIDUALS_PAGES,
        true);

    public static final PXSubject GROUPS_SUBJECT = new StaticSubject(
        CONTACT_GROUP_SECTION,
        "groups",
        GROUPS_PAGES,
        true);

    public static final PXSubject SHARING_SUBJECT = new StaticSubject(
        SHARING_SHARING_SECTION,
        "sharing",
        SHARING_PAGES,
        true);

    public static final PXSubject BASIC_CONFIGURATION_SUBJECT = new StaticSubject(
        CONFIGURE_BASIC_SECTION,
        "basic-configuration",
        BASIC_CONFIGURATION_PAGES,
        true);

    public static final PXSubject ADVANCED_CONFIGURATION_SUBJECT = new StaticSubject(
        CONFIGURE_ADVANCED_SECTION,
        "advanced-configuration",
        ADVANCED_CONFIGURATION_PAGES,
        true);

    public static final PXSubject ALBUM_PROPERTIES_LIST_SUBJECT = new StaticSubject(
        CONFIGURE_ALBUM_PROPERTIES_SECTION,
        "album-properties-configuration",
        ALBUM_PROPERTIES_LIST_PAGES,
        true);

    public static final PXSubject LOGOUT_SUBJECT = new StaticSubject(
        LOGOUT_LOGOUT_SECTION,
        "logout",
        LOGOUT_PAGES,
        true);

    private static final Log LOG = LogFactory.getLog( PXSubject.class);

    private static List _dynamicSubjectClasses;
    private static Map _labelKeyPageNameCache = new HashMap();

    private Section _section;
    private String _name;
    private String[] _pages;

    public PXSubject(Section section_, String name_, String[] pages_)
    {
        _section = section_;
        _name = name_;
        _pages = pages_;
    }

    private static PXStringBundle getStrings(Locale locale_)
    {
        PXStringBundle getStrings = null;

        if (locale_ != null)
        {
            getStrings = PXStringBundle.getBundle( PXSubject.class, locale_);
        }
        return getStrings;
    }

    private static String getLabel(String labelKey_, Locale locale_)
    {
        String getLabel = null;

        if ((labelKey_ != null) && (locale_ != null))
        {
            PXStringBundle strings = getStrings( locale_);

            getLabel = strings.getString( labelKey_);
        }
        return getLabel;
    }

    /**
     * get all proper subclasses of DynamicSubject
     */
    private static List getDynamicSubjectClasses()
    {
        if(  _dynamicSubjectClasses == null )
        {
            _dynamicSubjectClasses = new ArrayList();

            Class[] memberClasses = PXSubject.class.getClasses();

            LOG.debug("memberClasses: " + memberClasses);

            if (memberClasses != null)
            {
                for (int i = 0; i < memberClasses.length; i++)
                {
                    if ((DynamicSubject.class.isAssignableFrom( memberClasses[i]))
                        && !(DynamicSubject.class.equals( memberClasses[i])))
                    {
                        _dynamicSubjectClasses.add( memberClasses[i]);
                    }
                }
            }

            LOG.debug("_dynamicSubjectClasses: " + _dynamicSubjectClasses);
        }
        return _dynamicSubjectClasses;
    }

    private static Class getHandlerForTarget(Object target_)
    {
        Class getHandlerForTarget = null;

        if( target_ != null)
        {
            List dynamicSubjects = getDynamicSubjectClasses();
            if( dynamicSubjects != null)
            {
                Iterator classIterator = dynamicSubjects.iterator();
                while (classIterator.hasNext())
                {
                    Class dynamicSubjectClass = (Class) classIterator.next();
                    Object[] args = { target_ };

                    try
                    {
                        Boolean canHandle = (Boolean) PXObjectUtility.invokeTargetMethod(
                            "canHandleTarget",
                            args,
                            dynamicSubjectClass);

                        LOG.debug(dynamicSubjectClass + " can handle = " + canHandle);
                        if( canHandle.booleanValue())
                        {
                            getHandlerForTarget = dynamicSubjectClass;
                        }
                    }
                    catch (Exception e)
                    {
                        LOG.warn( null, e);
                    }
                }
            }
        }
        return getHandlerForTarget;
    }

    static PXSubject createSubjectForTarget(Object target_)
    {
        PXSubject createSubjectForTarget = null;

        LOG.debug("target_: " + target_);

        if (target_ != null)
        {
            Class targetHandler = getHandlerForTarget( target_);

            LOG.debug("targetHandler: " + targetHandler);

            if (targetHandler != null)
            {
                Object[] args = { target_ };

                try
                {
                    createSubjectForTarget = (PXSubject) PXObjectUtility.invokeTargetMethod(
                        "createInstanceForTarget",
                        args,
                        targetHandler);

                    LOG.debug("createSubjectForTarget: " +  createSubjectForTarget);
                }
                catch (Exception e)
                {
                    LOG.warn( null, e);
                }
            }
        }
        return createSubjectForTarget;
    }

    static int getIndexForArea(Area area_)
    {
        int getIndexForArea = -1;

        if( area_ != null)
        {
            for(int i=0;i<AREAS.length;i++)
            {
                if( area_.equals(AREAS[i]))
                {
                    getIndexForArea = i;
                    break;
                }
            }
        }
        return getIndexForArea;
    }

    static String getLabelForPageName(String pageName_, Locale locale_)
    {
        String getLabel = null;

        if( pageName_ != null)
        {
            String labelKey = getLabelKeyForPageName(pageName_);
            if( labelKey != null)
            {
                getLabel = getLabel(labelKey, locale_);
            }
        }
        return getLabel;
    }

    /**
     * searches the cache first. if that doesn't work, calls convertPageName...
     */
    private static String getLabelKeyForPageName(String pageName_)
    {
        String getLabelForPageName = null;

        if( pageName_ != null)
        {
            getLabelForPageName = (String)_labelKeyPageNameCache.get(pageName_);

            if( getLabelForPageName == null )
            {
                getLabelForPageName = convertPageNameToLabelKey(pageName_);

                if( getLabelForPageName != null)
                {
                    _labelKeyPageNameCache.put(pageName_, getLabelForPageName);
                }
            }
        }
        return getLabelForPageName;
    }

    /**
     * converts the camel case used for Java class names to all lowercase, dash separated
     * equivalent. So, MyClassName becomes my-class-name
     */
    static String convertPageNameToLabelKey(String pageName_)
    {
        String convertPageName = null;

        if( pageName_ != null)
        {
            int sourceSize = pageName_.length();
            StringBuffer buffer = new StringBuffer();
            for(int i=0;i<sourceSize; i++)
            {
                char aChar = pageName_.charAt(i);
                if( Character.isUpperCase(aChar))
                {
                    if( i >0)
                    {
                        buffer.append("-");
                    }
                    buffer.append( Character.toLowerCase( aChar));
                }
                else
                {
                    buffer.append(aChar);
                }
            }

            if( buffer.length() > 0)
            {
                buffer.append("-label");
            }
            convertPageName = buffer.toString();
        }
        return convertPageName;
    }

    public String getName()
    {
        return _name;
    }

    public Section getSection()
    {
        return _section;
    }

    public Area getArea()
    {
        return _section.getArea();
    }

    /*
      * @return List of page names that are applicable to this subject
      */
    public String[] getPages()
    {
        return _pages;
    }

    public boolean hasPage(String page_)
    {
        boolean hasPage = false;

        if( page_ != null)
        {
            if( _pages != null)
            {
                for(int i=0;i<_pages.length; i++)
                {
                    if(page_.equals(_pages[i]))
                    {
                        hasPage = true;
                        break;
                    }
                }
            }
        }
        return hasPage;
    }

    public String getStartingPage()
    {
        String getStartingPage = null;

        if( _pages != null)
        {
            getStartingPage = _pages[0];
        }
        return getStartingPage;
    }

    public abstract PXSubject getParent();

    public abstract List getSubjectPathElements(Locale locale_);

    public void truncateSubjectPath(int extent_)
    {
        throw new PXMethodNotImplementedException(null);
    }

    /**
     * a StaticSubject has no target. It produces a static, single element subjectPath
     * using the labelKey_
     */
    public static class StaticSubject extends PXSubject
    {
        private String _labelKey;

        private StaticSubject(
            Section section_,
            String name_,
            String[] pages_,
            boolean isDefault_)
        {
            super( section_, name_, pages_);

            if( isDefault_)
            {
                section_.setDefaultSubject(this);
            }
        }

        /**
         * it just so happens that none currently have a parent. Can change this
         * in future as need arises
         */
        public PXSubject getParent()
        {
            return null;
        }

        private String getLabelKey()
        {
            if( _labelKey == null)
            {
                _labelKey = this.getName() + "-subject-label";
            }
            return _labelKey;
        }

        public List getSubjectPathElements(Locale locale_)
        {
            String labelKey = this.getLabelKey();
            String label = getLabel(labelKey, locale_);
            List getSubjectPathElements = new ArrayList();

            getSubjectPathElements.add( label);

            return getSubjectPathElements;
        }

        public boolean equals(Object object_)
        {
            boolean equals = false;

            if (this == object_)
            {
                equals = true;
            }
            else if (object_.getClass() == this.getClass())
            {
                StaticSubject targetObject = (StaticSubject)object_;
                EqualsBuilder builder = new EqualsBuilder();

                builder.append(this.getName(), targetObject.getName());
                builder.append(this.getSection(), targetObject.getSection());

                equals = builder.isEquals();
            }
            return equals;
        }

        public int hashCode()
        {
            HashCodeBuilder builder = new HashCodeBuilder( 109, 87);

            builder.append(this.getName());
            builder.append(this.getSection());

            return builder.toHashCode();

        }

        public String toString()
        {
            ToStringBuilder builder = new ToStringBuilder( this);

            builder.append( "name", this.getName());
            builder.append( "section", this.getSection());

            return builder.toString();
        }
    }

    /**
     * a DynamicSubject generates a subjectPath from the target_ object. Each
     * subclass must also implement: static canHandleTarget(Object target_)
     */
    public abstract static class DynamicSubject extends PXSubject
    {
        private Serializable _target;

        private DynamicSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_);

            _target = target_;
        }

        public Serializable getTarget()
        {
            return _target;
        }

        protected void setTarget(Serializable target_)
        {
            _target = target_;
        }

        public boolean equals(Object object_)
        {
            boolean equals = false;

            if (this == object_)
            {
                equals = true;
            }
            else if (object_.getClass() == this.getClass())
            {
                DynamicSubject targetObject = (DynamicSubject)object_;
                EqualsBuilder builder = new EqualsBuilder();

                builder.append(this.getName(), targetObject.getName());
                builder.append(this.getSection(), targetObject.getSection());
                builder.append(_target, targetObject._target);
                equals = builder.isEquals();
            }
            return equals;
        }

        public int hashCode()
        {
            HashCodeBuilder builder = new HashCodeBuilder( 121, 91);

            builder.append(this.getName());
            builder.append(this.getSection());
            builder.append(_target);

            return builder.toHashCode();

        }

        public String toString()
        {
            ToStringBuilder builder = new ToStringBuilder( this);

            builder.append(this.getName());
            builder.append(this.getSection());
            builder.append(_target);

            return builder.toString();
        }

    }

    /**
     * Where the target_ is a PXFilePath that satisfies:
     * filePath.isAcceptedBy(PXFileFilters.getDirectoryFileFilter) == true
     */
    public static class FolderSubject extends DynamicSubject
    {
        private static final String ROOT_SUBJECT_PATH_ELEMENT = "/";

        private static final String NAME = "folder";

        private FolderSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_, target_);
        }

        static FolderSubject createInstanceForTarget(Serializable filePath_)
        {
            return new FolderSubject(
                PHOTO_BYALBUM_SECTION,
                NAME,
                FOLDER_PAGES,
                filePath_);
        }

        static FolderSubject createDefault()
        {
			PXFilePath filePath = PXApplication.getApplication().getConfiguration().getImageRoot();

            LOG.debug("filePath: "  + filePath);
            FolderSubject createDefault = createInstanceForTarget( filePath);
            LOG.debug("createDefault: " + createDefault);

            return createDefault;
        }

        static boolean canHandleTarget(Object target_)
        {
            boolean canHandleTarget = false;

            if (target_ instanceof PXFilePath)
            {
                PXFilePath targetPath = (PXFilePath) target_;

                if (targetPath.isAcceptedBy( PXFileFilters.getPXDirectoryFileFilter()))
                {
                    canHandleTarget = true;
                }
            }
            return canHandleTarget;
        }

        public PXSubject getParent()
        {
            return null;
        }

        public List getSubjectPathElements(Locale locale_)
        {
            List getSubjectPathElements = new ArrayList();

            getSubjectPathElements.add(ROOT_SUBJECT_PATH_ELEMENT);

			PXFilePath imageRoot = PXApplication.getApplication().getConfiguration().getImageRoot();
            PXFilePath targetPath = (PXFilePath)this.getTarget();
            List difference = imageRoot.getDifference(targetPath);

            if( difference != null)
            {
                getSubjectPathElements.addAll(difference);
            }

            return getSubjectPathElements;
        }

        public void truncateSubjectPath(int extent_)
        {
            PXFilePath target = (PXFilePath)this.getTarget();
            PXFilePath newTarget = target.pathByTruncatingPathElements(extent_);

            this.setTarget(newTarget);
        }
    }

    /**
     * Where the target is a PXFilePath that satisfies:
     * filePath.isAcceptedBy(PXFileFilters.getPXAlbumFileFilter) == true
     */
    public static class AlbumSubject extends DynamicSubject
    {
        private static final String NAME = "album";

        private AlbumSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_, target_);
        }

        static AlbumSubject createInstanceForTarget(Serializable filePath_)
        {
            return new AlbumSubject(
                PHOTO_BYALBUM_SECTION,
                NAME,
                ALBUM_PAGES,
                filePath_);
        }

        static boolean canHandleTarget(Object target_)
        {
            boolean canHandleTarget = false;

            if (target_ instanceof PXFilePath)
            {
                PXFilePath targetPath = (PXFilePath) target_;

                if (targetPath.isAcceptedBy( PXFileFilters.getPXAlbumFileFilter()))
                {
                    canHandleTarget = true;
                }
            }
            return canHandleTarget;
        }

        public PXSubject getParent()
        {
            PXFilePath targetPath = (PXFilePath)this.getTarget();
            PXFilePath parentPath = targetPath.pathByRemovingLastPathElement();

            return FolderSubject.createInstanceForTarget(parentPath);
        }

        public List getSubjectPathElements(Locale locale_)
        {
            List getSubjectPathElements = new ArrayList();
            PXFilePath targetPath = (PXFilePath)this.getTarget();

            getSubjectPathElements.add( targetPath.getLastPathElement());

            return getSubjectPathElements;
        }
    }

    /**
     * Where the target is a PXFilePath that satisfies:
     * filePath.isAcceptedBy(PXFileFilters.getPXImageFileFilter) == true
     */
    public static class ImageSubject extends DynamicSubject
    {
        private static final String NAME = "image";

        private ImageSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_, target_);
        }

        static ImageSubject createInstanceForTarget(Serializable filePath_)
        {
            return new ImageSubject(
                PHOTO_BYALBUM_SECTION,
                NAME,
                IMAGE_PAGES,
                filePath_);
        }

        static boolean canHandleTarget(Object target_)
        {
            boolean canHandleTarget = false;

            if (target_ instanceof PXFilePath)
            {
                PXFilePath targetPath = (PXFilePath) target_;

                if (targetPath.isAcceptedBy( PXFileFilters.getPXImageFileFilter()))
                {
                    canHandleTarget = true;
                }
            }
            return canHandleTarget;
        }

        public PXSubject getParent()
        {
            PXFilePath targetPath = (PXFilePath)this.getTarget();
            PXFilePath parentPath = targetPath.pathByRemovingLastPathElement();

            return AlbumSubject.createInstanceForTarget(parentPath);
        }

        public List getSubjectPathElements(Locale locale_)
        {
            List getSubjectPathElements = new ArrayList();
            PXFilePath targetPath = (PXFilePath)this.getTarget();

            getSubjectPathElements.add( targetPath.getLastPathElement());

            return getSubjectPathElements;
        }
    }

    /**
     * Where the target is a PXPerson
     */
    public static class IndividualContactSubject extends DynamicSubject
    {
        private static final String NAME = "individual";

        private IndividualContactSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_, target_);
        }

        static IndividualContactSubject createInstanceForTarget(Serializable person_)
        {
            return new IndividualContactSubject(
                CONTACT_INDIVIDUAL_SECTION,
                NAME,
                INDIVIDUAL_PAGES,
                person_);
        }

        static boolean canHandleTarget(Object target_)
        {
            boolean canHandleTarget = false;

            if (target_ instanceof PXPerson)
            {
                    canHandleTarget = true;
            }
            return canHandleTarget;
        }

        public PXSubject getParent()
        {
            return INDIVIDUALS_SUBJECT;
        }

        public List getSubjectPathElements(Locale locale_)
        {
            List getSubjectPathElements = new ArrayList();
            PXPerson targetPerson = (PXPerson)this.getTarget();

            getSubjectPathElements.add( targetPerson.getName());

            return getSubjectPathElements;
        }
    }

    public static class GroupContactSubject extends DynamicSubject
    {
        private static final String NAME = "group";

        private GroupContactSubject(
            Section section_,
            String name_,
            String[] pages_,
            Serializable target_)
        {
            super( section_, name_, pages_, target_);
        }

        static GroupContactSubject createInstanceForTarget(Serializable group_)
        {
            return new GroupContactSubject(
                CONTACT_GROUP_SECTION,
                NAME,
                GROUP_PAGES,
                group_);
        }

        static boolean canHandleTarget(Object target_)
        {
            boolean canHandleTarget = false;

            if (target_ instanceof PXGroup)
            {
                    canHandleTarget = true;
            }
            return canHandleTarget;
        }

        public PXSubject getParent()
        {
            return GROUPS_SUBJECT;
        }

        public List getSubjectPathElements(Locale locale_)
        {
            List getSubjectPathElements = new ArrayList();
            PXGroup targetGroup = (PXGroup)this.getTarget();

            getSubjectPathElements.add( targetGroup.getName());

            return getSubjectPathElements;
        }
    }

    /**
     * top-level navigational divisions
     */
    public static class Area extends Object
    {
        private String _name;
        private List _sections;
        private String _labelKey;

        private Area(String name_)
        {
            _name = name_;
        }

        public String getName()
        {
            return _name;
        }

        private String getLabelKey()
        {
            if( _labelKey == null)
            {
                _labelKey = _name + "-area-label";
            }
            return _labelKey;
        }

        public String getLabel(Locale locale_)
        {
            String labelKey = this.getLabelKey();

            return PXSubject.getLabel(labelKey, locale_);
        }

        private void addSection(Section section_)
        {
            if (section_ != null)
            {
                if (_sections == null)
                {
                    _sections = new ArrayList();
                }

                _sections.add( section_);
            }
        }

        /**
         * @return List of Section
         */
        public List getSections()
        {
            return _sections;
        }

        public Section getStartingSection()
        {
            Section getStartingSection = null;

            if( _sections != null)
            {
                getStartingSection = (Section)_sections.get(0);
            }

            LOG.debug("getStartingSection: " + getStartingSection);
            return getStartingSection;
        }

        public boolean equals(Object object_)
        {
            boolean equals = false;

            if (this == object_)
            {
                equals = true;
            }
            else if (object_.getClass() == this.getClass())
            {
                Area targetObject = (Area)object_;
                EqualsBuilder builder = new EqualsBuilder();

                builder.append(_name, targetObject._name);
                equals = builder.isEquals();
            }
            return equals;
        }

        public int hashCode()
        {
            return new HashCodeBuilder( 107, 83).append( _name).toHashCode();
        }

        public String toString()
        {
            ToStringBuilder builder = new ToStringBuilder( this);

            builder.append( "_name", _name);

            return builder.toString();
        }
    }

    /**
     * 2nd-lvel navigational divisions
     */
    public static class Section extends Object
    {
        private String _name;
        private Area _area;
        private PXSubject _defaultSubject;
        private String _labelKey;

        private Section(Area area_, String name_)
        {
            _area = area_;
            _name = name_;

            area_.addSection(this);
        }

        public String getName()
        {
            return _name;
        }

        private String getLabelKey()
        {
            if( _labelKey == null)
            {
                _labelKey = _name + "-section-label";
            }
            return _labelKey;
        }

        public String getLabel(Locale locale_)
        {
            String labelKey = this.getLabelKey();

            return PXSubject.getLabel(labelKey, locale_);
        }

        public Area getArea()
        {
            return _area;
        }

        public PXSubject getDefaultSubject()
        {
            return _defaultSubject;
        }

        private void setDefaultSubject(PXSubject defaultSubject_)
        {
            _defaultSubject = defaultSubject_;
        }

        public boolean equals(Object object_)
        {
            boolean equals = false;

            if (this == object_)
            {
                equals = true;
            }
            else if (object_.getClass() == this.getClass())
            {
                Section targetObject = (Section)object_;
                EqualsBuilder builder = new EqualsBuilder();

                builder.append(_name, targetObject._name);
                builder.append(_area, targetObject._area);
                equals = builder.isEquals();
            }
            return equals;
        }

        public int hashCode()
        {
            HashCodeBuilder builder = new HashCodeBuilder( 109, 87);

            builder.append(_name);
            builder.append(_area);

            return builder.toHashCode();

        }

        public String toString()
        {
            ToStringBuilder builder = new ToStringBuilder( this);

            builder.append( "_name", _name);
            builder.append( "_area", _area);

            return builder.toString();
        }
    }

    public static class ByAlbumSection extends Section
    {
        private ByAlbumSection(Area area_, String name_)
        {
            super( area_, name_);
        }

        public PXSubject getDefaultSubject()
        {
            return FolderSubject.createDefault();
        }

    }
}
