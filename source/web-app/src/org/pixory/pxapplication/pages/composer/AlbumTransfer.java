// $Id: AlbumTransfer.java,v 1.1 2004/11/23 04:10:20 jpanico Exp $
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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.request.IUploadFile;

import org.pixory.pxfoundation.PXFilePath;
import org.pixory.pxfoundation.PXFileUtility;
import org.pixory.pxfoundation.PXJob;
import org.pixory.pxfoundation.PXStreamUtility;
import org.pixory.pxfoundation.PXZip;

import org.pixory.pxtapestry.PXMimeContentFile;
import org.pixory.pxtapestry.PXMimeContentPage;

import org.pixory.pxmodel.PXAlbumArchive;
import org.pixory.pxmodel.PXFileFilters;

public class AlbumTransfer extends EditorComposerPage
{
	private static final Log LOG = LogFactory.getLog( AlbumTransfer.class);

	private static final String UPLOAD_SUCCESS_MESSAGE_KEY = "upload-success-message";
	private static final String NO_FILE_MESSAGE_KEY = "no-file-message";
	private static final String UPLOAD_ERROR_MESSAGE_KEY = "upload-error-message";
	private static final String UNZIP_RUNNING_MESSAGE_KEY = "unzip-running-message";
	private static final String UNZIP_DONE_MESSAGE_KEY = "unzip-done-message";
	private static final String UNZIP_EXCEPTION_MESSAGE_KEY = "unzip-exception-message";
	private static final String UNRECOGNIZED_FILE_TYPE_MESSAGE_KEY = "unrecognized-file-type-message";
	private static final String NO_IMAGE_FILES_MESSAGE_KEY = "no-image-files-message";

	private static final String UNZIP_JOB_KEY = "unzip";

	private IUploadFile _uploadFile;
	private File _uploadDirectory;
	/**
	 * keep reference so that we can delete the file on detach
	 */
	private PXAlbumArchive _downloadArchive;

	public String getDownloadArchiveDescription()
	{
		String getDownloadArchiveDescription = null;
		PXAlbumArchive archive = this.getDownloadArchive();

		if (archive != null)
		{
			getDownloadArchiveDescription = archive.getShortDescription( this.getLocale());
		}
		return getDownloadArchiveDescription;
	}

	/*
	 * called after the uploaded file has been fully received and placed into the
	 * album directory. @return returns error message, or null for success
	 */
	private void processUploadedFile(File uploadedFile_, IRequestCycle cycle_)
	{
		if (uploadedFile_ != null)
		{
			if (PXFileFilters.getPXImageFileFilter().accept( uploadedFile_))
			{
				// it's an image, so we're done
			}
			else if (PXFileFilters.getPXArchiveFileFilter().accept( uploadedFile_))
			{
				File albumDirectory = this.getAlbumFilePath().getFile();

				try
				{
					PXZip unzipper = PXZip.getInstance();
					PXJob job = new PXJob( unzipper, "unzip", new Object[] {
						uploadedFile_,
						albumDirectory }, Thread.NORM_PRIORITY);

					this.runJobWithKey( job, UNZIP_JOB_KEY, cycle_);
				}
				catch (Exception e)
				{
					LOG.warn( null, e);

					String errorMessage = this.format(
						UNZIP_EXCEPTION_MESSAGE_KEY,
						e.getMessage());
					this.addErrorMessage( errorMessage);
				}
			}
			else
			{
				uploadedFile_.delete();
				String uploadExtension = PXFileUtility.getExtension( uploadedFile_);
				String errorMessage = this.format(
					UNRECOGNIZED_FILE_TYPE_MESSAGE_KEY,
					uploadExtension);

				this.addErrorMessage( errorMessage);
			}
		}
	}

	public IUploadFile getUploadFile()
	{
		return _uploadFile;
	}

	public void setUploadFile(IUploadFile uploadFile)
	{
		_uploadFile = uploadFile;
	}

	public PXAlbumArchive getDownloadArchive()
	{
		if (_downloadArchive == null)
		{
			_downloadArchive = new PXAlbumArchive( this.getAlbumContent());
		}
		return _downloadArchive;
	}

	private File getUploadDirectory()
	{
		if (_uploadDirectory == null)
		{
			PXFilePath anAlbumPath = this.getAlbumFilePath();
			if (anAlbumPath != null)
			{
				_uploadDirectory = anAlbumPath.getFile();
			}
		}
		return _uploadDirectory;
	}

	/**
	 * the uploadForm listener method
	 */
	public void upload(IRequestCycle cycle_)
	{

		try
		{
			if (_uploadFile != null)
			{
				String uploadFileName = _uploadFile.getFileName();

				LOG.debug( "anUploadFileName: '" + uploadFileName + "'");

				try
				{
					//anUploadFileName.length == 0 signifies no file selected
					if ((uploadFileName != null) && (uploadFileName.length() > 0))
					{
						File anUploadDirectory = this.getUploadDirectory();
						File anUploadFile = new File(
							anUploadDirectory,
							uploadFileName);

						// XXX no longer necessary with the new FileUpload
						PXStreamUtility.copyStreamToFile(
							_uploadFile.getStream(),
							anUploadFile);

						String uploadedFileName = anUploadFile.getName();
						String uploadedFileSize = Long.toString( anUploadFile.length());
						String successMessage = this.format(
							UPLOAD_SUCCESS_MESSAGE_KEY,
							uploadedFileName,
							uploadedFileSize);

						this.addSuccessMessage( successMessage);
						this.processUploadedFile( anUploadFile, cycle_);
					}
					else
					{
						String message = this.getMessage( NO_FILE_MESSAGE_KEY);

						this.addErrorMessage( message);
					}
				}
				catch (Exception e)
				{
					LOG.warn( null, e);
					String errorMessage = this.format(
						UPLOAD_ERROR_MESSAGE_KEY,
						uploadFileName);

					this.addErrorMessage( errorMessage);
				}
			}
		}
		catch (Exception e)
		{
			LOG.warn( null, e);
		}
	}

	/**
	 * the downloadForm listener method.
	 */
	public void download(IRequestCycle cycle)
	{
		PXAlbumArchive anArchive = this.getDownloadArchive();

		LOG.debug( anArchive.getDescriptionMap( this.getLocale()));

		File anArchiveDirectory = this.getDownloadArchiveDirectory();
		File anArchiveFile = anArchive.getArchiveFile( anArchiveDirectory);

		if (!anArchive.isEmpty())
		{
			try
			{
				PXMimeContentFile aContentFile = new PXMimeContentFile(
					anArchiveFile);
				PXMimeContentPage aPage = new PXMimeContentPage( aContentFile);

				cycle.activate( aPage);
			}
			catch (Exception e)
			{
				LOG.warn( null, e);
				this.addErrorMessage( e.getMessage());
			}
		}
		else
		{
			String errorMessage = this.getMessage( NO_FILE_MESSAGE_KEY);

			this.addErrorMessage( errorMessage);
		}
	}

	public String getRunningMessageForJob(
		PXJob job_,
		String key_,
		IRequestCycle cycle_)
	{
		String getRunningMessage = null;

		if (key_ != null)
		{
			if (key_.equals( UNZIP_JOB_KEY))
			{
				StringBuffer messageBuffer = new StringBuffer();
				String successMessage = this.getDisplayMessage();

				if (successMessage != null)
				{
					messageBuffer.append( successMessage);
				}

				String runningMessage = this.getMessage( UNZIP_RUNNING_MESSAGE_KEY);
				messageBuffer.append( runningMessage);

				getRunningMessage = messageBuffer.toString();
			}
		}
		return getRunningMessage;
	}

	public void handleJobDone(PXJob job_, String key_, IRequestCycle cycle_)
	{
		LOG.debug( "job: " + job_ + " key: " + key_);

		if ((job_ != null) && (key_ != null))
		{
			if (job_.getStatus() == PXJob.DONE)
			{
				if (key_.equals( UNZIP_JOB_KEY))
				{
					Integer unzipCount = (Integer) job_.getReturnValue();
					String successMessage = this.format(
						UNZIP_DONE_MESSAGE_KEY,
						unzipCount);

					this.addSuccessMessage( successMessage);
				}
			}
			else if (job_.getStatus() == PXJob.ABORTED)
			{
				Throwable exception = job_.getException();

				LOG.warn( null, exception);

				this.addErrorMessage( exception.getMessage());
			}
		}
		else
		{
			LOG.warn( "null job or key");
		}
	}

	/**
	 * @return the directory in which to create the archive file; for now we put
	 *         it in the album directory itself
	 */
	private File getDownloadArchiveDirectory()
	{
		return this.getAlbumContent().getAlbumPath();
	}

	public void detach()
	{
		_uploadFile = null;
		_uploadDirectory = null;

		if (_downloadArchive != null)
		{
			_downloadArchive.delete();
			_downloadArchive = null;
		}

		super.detach();
	}

}