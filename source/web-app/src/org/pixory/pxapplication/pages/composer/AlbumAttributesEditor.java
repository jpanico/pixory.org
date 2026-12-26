// $Id: AlbumAttributesEditor.java,v 1.2 2005/01/18 22:34:39 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.form.IPropertySelectionModel;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXJob;

import org.pixory.pxmodel.PXAlbumContent;

import org.pixory.pxapplication.PXComposerVisit;
import org.pixory.pxapplication.classes.PXApplicationThumbnailer;

public class AlbumAttributesEditor extends EditorComposerPage
{
	private static final Log LOG = LogFactory.getLog( AlbumAttributesEditor.class);

	private static final String CLEAR_SUCCESS_MESSAGE_KEY = "clear-success-message";
	private static final String GENERATE_CACHE_JOB_KEY = "generate";
	private static final String GENERATE_CACHE_RUNNING_MESSAGE_KEY = "generate-cache-running-message";
	private static final String GENERATE_CACHE_DONE_MESSAGE_KEY = "generate-cache-done-message";
	private static final String GENERATE_CACHE_PROBLEM_MESSAGE_KEY = "generate-cache-problem-message";

	private static final int[] ROW_COLUMN_OPTIONS = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };

	private static IPropertySelectionModel _rowColumnNumberModel;

	public IPropertySelectionModel getRowColumnNumberModel()
	{
		if (_rowColumnNumberModel == null)
		{
			_rowColumnNumberModel = new RowColumnNumberModel( ROW_COLUMN_OPTIONS);
		}
		return _rowColumnNumberModel;
	}

	/**
	 * listener method
	 */
	public void generateThumbnailCache(IRequestCycle cycle)
	{
		try
		{
			PXFilePath anAlbumPath = this.getAlbumFilePath();

			if (anAlbumPath != null)
			{
				File anAlbumDir = anAlbumPath.getFile();
				PXComposerVisit aVisit = (PXComposerVisit) this.getVisit();
				PXJob aThumbnailerJob = PXApplicationThumbnailer.createThumbnailerJobForPath(
					aVisit,
					anAlbumDir);

				this.runJobWithKey( aThumbnailerJob, GENERATE_CACHE_JOB_KEY, cycle);
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	public void clearThumbnailCache(IRequestCycle cycle)
	{
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			if (anAlbumContent.clearCachedThumbnails())
			{
				String message = this.getMessage( CLEAR_SUCCESS_MESSAGE_KEY);

				this.addSuccessMessage( message);
			}
		}
	}

	public String getRunningMessageForJob(
		PXJob job,
		String key,
		IRequestCycle cycle)
	{
		String getRunningMessage = null;

		if (key != null)
		{
			if (key.equals( GENERATE_CACHE_JOB_KEY))
			{
				String message = this.getMessage( GENERATE_CACHE_RUNNING_MESSAGE_KEY);

				getRunningMessage = message;
			}
		}
		return getRunningMessage;
	}

	public void handleJobDone(PXJob job, String key, IRequestCycle cycle)
	{
		LOG.debug( "job: " + job + " key: " + key);

		if ((job != null) && (key != null))
		{
			if (key.equals( GENERATE_CACHE_JOB_KEY))
			{
				if (job.getStatus() == PXJob.DONE)
				{
					String message = this.getMessage( GENERATE_CACHE_DONE_MESSAGE_KEY);

					this.addSuccessMessage( message);
				}
				else if (job.getStatus() == PXJob.ABORTED)
				{
					String message = this.getMessage( GENERATE_CACHE_PROBLEM_MESSAGE_KEY);

					this.addErrorMessage( message);
					LOG.warn( job.getException());
				}
				// ack! how the hell did we get there?
				else
				{
					LOG.warn( "invalid job status: " + job.getStatus()
						+ " for key: " + key);
				}
			}
		}
		else
		{
			LOG.warn( "null job or key");
		}
	}

	private static class RowColumnNumberModel extends Object implements
		IPropertySelectionModel
	{
		private static final Log LOG = LogFactory.getLog( RowColumnNumberModel.class);

		private static final String OPTION_KEY = "optionKey";
		private static final String VALUE_KEY = "valueKey";
		private static final String LABEL_KEY = "labelKey";

		private Map[] _model;

		private RowColumnNumberModel(int[] rowColumnOptions)
		{
			if (rowColumnOptions != null)
			{
				_model = new Map[rowColumnOptions.length];

				for (int i = 0; i < rowColumnOptions.length; i++)
				{
					Map anEntry = new HashMap( 4);

					anEntry.put( OPTION_KEY, new Integer( rowColumnOptions[i]));
					anEntry.put( VALUE_KEY, Integer.toString( rowColumnOptions[i]));
					anEntry.put( LABEL_KEY, Integer.toString( rowColumnOptions[i]));

					_model[i] = anEntry;
				}
			}
			else
			{
				String aMessage = "RowColumnNumberModel(int[] ) does not accept null arguments";

				throw new IllegalArgumentException( aMessage);
			}
		}

		public int getOptionCount()
		{
			return _model.length;
		}

		public Object getOption(int index)
		{
			return _model[index].get( OPTION_KEY);
		}

		public String getLabel(int index)
		{
			return (String) _model[index].get( LABEL_KEY);
		}

		public String getValue(int index)
		{
			return (String) _model[index].get( VALUE_KEY);
		}

		public Object translateValue(String value)
		{
			Object translateValue = null;

			if (value != null)
			{
				for (int i = 0; i < _model.length; i++)
				{
					String aValue = (String) _model[i].get( VALUE_KEY);
					if (aValue.equals( value))
					{
						translateValue = _model[i].get( OPTION_KEY);
						break;
					}
				}
			}
			return translateValue;
		}
	}
}