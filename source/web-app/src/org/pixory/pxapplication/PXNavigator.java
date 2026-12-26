//$Id: PXNavigator.java,v 1.7 2005/02/07 01:00:18 jpanico Exp $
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

import org.apache.commons.lang.Validate;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.PageRedirectException;
import org.pixory.pxapplication.components.PXPageSelectorDelegate;
import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXListUtility;
import org.pixory.pxtapestry.PXBasePage;
import org.pixory.pxtapestry.PXMenuBarDelegate;
import org.pixory.pxtapestry.PXMenuPaneDelegate;
import org.pixory.pxtapestry.PXPathBarDelegate;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class PXNavigator implements PXMenuBarDelegate,
    PXMenuPaneDelegate, PXPathBarDelegate, PXPageSelectorDelegate, Serializable
{
    private static final Log LOG = LogFactory.getLog( PXNavigator.class);

    /**
     * remember last selection for each Area
     */
    private Selection[] _selections = new Selection[PXSubject.AREAS.length];
    private int _currentSelectionIndex;
    private List _menuBarLabels;

    public PXNavigator()
    {
    }

    public void selectArea(PXSubject.Area area_, IRequestCycle cycle_)
    {
        LOG.debug("area_: " + area_);

        if( area_ != null)
        {
            int areaIndex = PXSubject.getIndexForArea(area_);

            this.selectAreaAtIndex(areaIndex, cycle_);
        }
    }

    private void selectAreaAtIndex(int areaIndex_, IRequestCycle cycle_)
    {
        LOG.debug("areaIndex: " + areaIndex_);

        _currentSelectionIndex = areaIndex_;

        Selection selection = this.getSelection()	;

        this.activatePage(selection.getPage(), cycle_);
    }

    public void selectSection(PXSubject.Section section_, IRequestCycle cycle_)
    {
        LOG.debug("section_: " + section_);

        if( section_ != null)
        {
            int areaIndex = PXSubject.getIndexForArea(section_.getArea());

            LOG.debug("areaIndex: " + areaIndex);
            PXSubject subject = section_.getDefaultSubject();
            String selectedPage = subject.getStartingPage();
            Selection selection = new Selection(subject, selectedPage);

            _selections[areaIndex] = selection;
            _currentSelectionIndex = areaIndex;
            this.activatePage(selection.getPage(), cycle_);
        }
    }

    /**
     * select subject_ and whatever default page that implies
     */
    public void selectSubject(Object subject_, IRequestCycle cycle_)
    {
        LOG.debug("subject_: " + subject_);

        this.selectSubjectAndPage(subject_, null, cycle_);
    }

    /**
     * select page named pageName_, leaving the subject unchanged
     */
    public void selectPage(String pageName_, IRequestCycle cycle_)
    {
        if (pageName_ != null)
        {
            Selection currentSelection = this.getSelection();
            PXSubject currentSubject = currentSelection.getSubject();

            Validate.isTrue( currentSubject.hasPage( pageName_));

            Selection newSelection = new Selection( currentSubject, pageName_);

            _selections[_currentSelectionIndex] = newSelection;
            this.activatePage( pageName_, cycle_);
        }
    }

    public void selectSubjectAndPage(
        Object subject_,
        String pageName_,
        IRequestCycle cycle_)
    {
        LOG.debug("subject_: " + subject_);

        if( subject_ != null)
        {
            PXSubject subject = getSubjectForTarget(subject_);

            LOG.debug("subject: " + subject);

            int areaIndex = PXSubject.getIndexForArea(subject.getArea());
            LOG.debug("areaIndex: " + areaIndex);
            String selectedPage = pageName_;

            if( selectedPage == null)
            {
                selectedPage = subject.getStartingPage();
            }

            Validate.isTrue( subject.hasPage( selectedPage));

            Selection selection = new Selection(subject, selectedPage);

            _selections[areaIndex] = selection;
            _currentSelectionIndex = areaIndex;

            if( cycle_ != null)
            {
                this.activatePage(selection.getPage(), cycle_);
            }
        }
    }

    public String getLastPathElementForCurrentSubject(IRequestCycle cycle_)
    {
        String getLast = null;
        Selection selection = this.getSelection();
        PXSubject currentSubject = selection.getSubject();

        if( currentSubject != null)
        {
            Locale locale = cycle_.getEngine().getLocale();
            List pathElements = currentSubject.getSubjectPathElements(locale);

            getLast = (String)PXListUtility.getLast(pathElements);
        }

        return getLast;
    }

    /**
     * @param target_ can be either a PXSubject or a target for a
     * PXSubject
     */
    private static PXSubject getSubjectForTarget(Object target_)
    {
        PXSubject getSubjectForTarget = null;

        if( target_ != null)
        {
            if( target_ instanceof PXSubject)
            {
                getSubjectForTarget = (PXSubject)target_;
            }
            else
            {
                getSubjectForTarget = PXSubject.createSubjectForTarget(target_);
            }
        }
        return getSubjectForTarget;
    }

    // XXX NEEDS TESTING!!!
    public void redirectToSubject(
        Object subject_,
        String message_,
        IRequestCycle cycle_)
    {
        PXSubject subject = getSubjectForTarget(subject_);

        LOG.debug("subject: " + subject);

        this.selectSubject( subject, cycle_);

        throw new PageRedirectException(
            message_,
            null,
            null,
            subject.getStartingPage());
    }

    // XXX NEEDS TESTING!!!
    public void redirectToPage(
        String pageName_,
        String message_,
        IRequestCycle cycle_)
    {
        this.selectPage( pageName_, cycle_);

        throw new PageRedirectException(
            message_,
            null,
            null,
            pageName_);
    }

    public PXSubject getCurrentSubject()
    {
        Selection currentSelection = this.getSelection();

        return currentSelection.getSubject();
    }

    public String getCurrentPage()
    {
        Selection currentSelection = this.getSelection();

        return currentSelection.getPage();
    }

    /**
     * primitive method that knows how to ensure that there are default values for
     * the returned selection. Higher level methods should go through this whereever
     * possible
     */
    private Selection getSelection()
    {
        Selection getSelection = _selections[_currentSelectionIndex];

        LOG.debug("getSelection: " + getSelection);

        if (getSelection == null)
        {
            PXSubject selectedSubject = PXSubject.AREAS[_currentSelectionIndex].getStartingSection().getDefaultSubject();
            LOG.debug("selectedSubject: " + selectedSubject);

            String selectedPage = selectedSubject.getStartingPage();
            LOG.debug("selectedPage: " + selectedPage);

            getSelection = new Selection( selectedSubject, selectedPage);
            _selections[_currentSelectionIndex] = getSelection;
        }
        return getSelection;
    }

    public List getMenuBarLabels(IRequestCycle cycle_)
    {
        if( _menuBarLabels == null)
        {
            Locale locale = cycle_.getEngine().getLocale();

            _menuBarLabels = new ArrayList();

            for(int i=0;i<PXSubject.AREAS.length;i++)
            {
                _menuBarLabels.add( PXSubject.AREAS[i].getLabel(locale));
            }
        }
        return _menuBarLabels;
    }

    public String getSelectedMenuBarLabel(IRequestCycle cycle_)
    {
        Locale locale = cycle_.getEngine().getLocale();

        return PXSubject.AREAS[_currentSelectionIndex].getLabel(locale);
    }

    public void selectMenuBarLabel(String label_, IRequestCycle cycle_)
    {
        if( label_ != null)
        {
            List menuBarLabels = this.getMenuBarLabels(cycle_);
            int selectionIndex = menuBarLabels.indexOf(label_);

            this.selectAreaAtIndex(selectionIndex, cycle_);
        }
    }

    public List getMenuPaneLabels(IRequestCycle cycle_)
    {
        List getMenuPaneLabels = new ArrayList();
        List sections = PXSubject.AREAS[_currentSelectionIndex].getSections();

        if( sections != null)
        {
            Locale locale = cycle_.getEngine().getLocale();
            Iterator sectionIterator = sections.iterator();
            while(sectionIterator.hasNext())
            {
                PXSubject.Section section = (PXSubject.Section)sectionIterator.next();
                String sectionLabel = section.getLabel(locale);

                getMenuPaneLabels.add(sectionLabel);
            }
        }

        LOG.debug("getMenuPaneLabels: " + getMenuPaneLabels);
        return getMenuPaneLabels;
    }

    public String getSelectedMenuPaneLabel(IRequestCycle cycle_)
    {
        Selection selection = this.getSelection();
        PXSubject.Section selectedSection = selection.getSubject().getSection();
        Locale locale = cycle_.getEngine().getLocale();
        String getSelectedMenuPaneLabel = selectedSection.getLabel(locale);

        LOG.debug("getSelectedMenuPaneLabel: " +  getSelectedMenuPaneLabel);
        return getSelectedMenuPaneLabel;
    }

    public void selectMenuPaneLabel(String label_, IRequestCycle cycle_)
    {
        List menuPaneLabels = this.getMenuPaneLabels( cycle_);
        int selectedSectionIndex = menuPaneLabels.indexOf( label_);

        LOG.debug( "selectedSectionIndex: " + selectedSectionIndex);
        PXSubject.Area currentArea = PXSubject.AREAS[_currentSelectionIndex];
        List currentSections = currentArea.getSections();
        PXSubject.Section selectedSection = (PXSubject.Section) currentSections.get( selectedSectionIndex);

        this.selectSection( selectedSection, cycle_);
    }

    /**
     * PXPathBarDelegate method
     */
    public List getPathElements(IRequestCycle cycle_)
    {
        Locale locale = cycle_.getEngine().getLocale();

        return this.getSubjectPathElements(locale);
    }

    private List getSubjectPathElements(Locale locale_)
    {
        List getSubjectPathElements = new ArrayList();
        Selection selection = this.getSelection();
        PXSubject subject = selection.getSubject();

        while (subject != null)
        {
            LOG.debug( "subject: " + subject);

            getSubjectPathElements.addAll( 0, subject.getSubjectPathElements( locale_));
            LOG.debug("getSubjectPathElements: " + getSubjectPathElements);

            subject = subject.getParent();
        }

        return getSubjectPathElements;
    }

    /**
     * PXPathBarDelegate
     *
     * perform a "rewind" in order to determine which subject the path belongs to
     */
    public void selectPath(List path_, IRequestCycle cycle_)
    {
        // we need "top-down" chain
        List subjectChain = new ArrayList();
        Selection selection = this.getSelection();
        PXSubject subject = selection.getSubject();

        while (subject != null)
        {
            LOG.debug( "subject: " + subject);
            subjectChain.add(0, subject);
            subject = subject.getParent();
        }

        // now rewind
        List pathElements = new ArrayList();
        Locale locale = cycle_.getEngine().getLocale();
        Iterator subjectIterator = subjectChain.iterator();

        int selectedPathSize = path_.size();
        subject = null;
        while(subjectIterator.hasNext())
        {
            subject = (PXSubject)subjectIterator.next();
            LOG.debug("subject: " + subject);

            pathElements.addAll( subject.getSubjectPathElements( locale));
            LOG.debug("pathElements: " + pathElements);

            int pathElementsSize = pathElements.size();
            int pathSizeDifference = pathElementsSize - selectedPathSize;

            if( pathSizeDifference >= 0)
            {
                if( pathSizeDifference > 0)
                {
                    subject.truncateSubjectPath(pathSizeDifference);
                }
                break;
            }
        }

        if( subject != null)
        {
            this.selectSubject(subject, cycle_);
        }
    }

    /**
     * PXPageSelectorDelegate method
     */
    public String[] getPageLabels(IRequestCycle cycle_)
    {
        Selection selection = this.getSelection();
        String[] pageNames = selection.getSubject().getPages();
        String[] getPageLabels = new String[pageNames.length];
        Locale locale = cycle_.getEngine().getLocale();

        for(int i=0;i<pageNames.length;i++)
        {
            getPageLabels[i] = PXSubject.getLabelForPageName(pageNames[i], locale);
        }

        return getPageLabels;
    }

    /**
     * PXPageSelectorDelegate method
     */
    public String getSelectedPageLabel(IRequestCycle cycle_)
    {
        Selection selection = this.getSelection();
        Locale locale = cycle_.getEngine().getLocale();

        return PXSubject.getLabelForPageName(selection.getPage(), locale);
    }

    /**
     * PXPageSelectorDelegate method
     */
    public void selectPageLabel(String pageLabel_, IRequestCycle cycle_)
    {
        LOG.debug("pageLabel_: " + pageLabel_);

        Selection selection = this.getSelection();
        String[] pageNames = selection.getSubject().getPages();
        Locale locale = cycle_.getEngine().getLocale();
        String selectedPageName = null;

        for(int i=0;i<pageNames.length;i++)
        {
            String pageLabel = PXSubject.getLabelForPageName(pageNames[i], locale);

            if( pageLabel.equals(pageLabel_))
            {
                selectedPageName = pageNames[i];
                break;
            }
        }

        if( selectedPageName != null)
        {
            this.selectPage(selectedPageName, cycle_);
        }
    }

    /**
     * This is sort of a hack. It is purely a "convenience" method, not necessary for
     * proper functioning of the Navigator. It works only when the subject is under
     * the image root.
     */
    public PXFilePath getPathUnderImageRoot()
    {
        PXFilePath getPath = null;
        Selection selection = this.getSelection();

        if (selection != null)
        {
            PXSubject subject = selection.getSubject();

            LOG.debug("subject: " + subject);

            if ((subject instanceof PXSubject.FolderSubject)
                || (subject instanceof PXSubject.AlbumSubject)
                || (subject instanceof PXSubject.ImageSubject))
            {
                // these are elements relative to the image root
                List pathElements = this.getSubjectPathElements(null);

                LOG.debug("pathElements: " + pathElements);

                // the first element is a gratuitous '>'
                pathElements.remove( 0);

                PXFilePath imageRoot = PXApplication.getApplication().getConfiguration().getImageRoot();

                getPath = imageRoot.pathByAppendingPathElements( pathElements);

                LOG.debug("getPath: " + getPath);
            }
        }
        return getPath;
    }

    /**
     * page activation primitive that all page setting methods should go through
     */
    private void activatePage(String pageName_, IRequestCycle cycle_)
    {
        LOG.debug("page_: " + pageName_);

        PXBasePage page = null;

        try
        {
            page = (PXBasePage) cycle_.getPage( pageName_);

            cycle_.activate( page);
        }
        catch (PageRedirectException e)
        {
            LOG.info( null, e);
            cycle_.activate( e.getTargetPageName());
        }

    }

    private static class Selection extends Object
    {
        private PXSubject _subject;
        private String _page;

        private Selection(PXSubject subject_, String page_)
        {
            _subject = subject_;
            _page = page_;
        }

        public String getPage()
        {
            return _page;
        }

        public void setPage(String page_)
        {
            _page = page_;
        }

        public PXSubject getSubject()
        {
            return _subject;
        }

        public void setSubject(PXSubject subject_)
        {
            _subject = subject_;
        }
    }
}
