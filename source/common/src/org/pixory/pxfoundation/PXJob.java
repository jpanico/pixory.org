// $Id: PXJob.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

import java.lang.reflect.InvocationTargetException;

import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * N.B. Jobs always run as daemon
 */
public class PXJob extends Object
{
	private static final Log LOG = LogFactory.getLog( PXJob.class);

	public static final Status NOT_STARTED = new Status( "notstarted");
	public static final Status RUNNING = new Status( "running");
	public static final Status SUSPENDED = new Status( "suspended");
	public static final Status STOPPED = new Status( "stopped");
	public static final Status ABORTED = new Status( "aborted");
	public static final Status DONE = new Status( "done");

	private static final long NEVER_RESUME = Long.MAX_VALUE;
	private static final long NO_RESUME = Long.MIN_VALUE;

	private Status _status;
	private Object _returnValue;
	private Throwable _exception;
	private long _resumeTime;
	private Thread _thread;
	private int _priority;
	private JobRunner _jobRunner;
	// control threads "communicate" with the job thread via
	// this mechanism
	private StatusCheck _statusCheck;

	/**
	 * N.B. stop(ping) a running job simply sets a flag instructing the job
	 * thread to interrupt itself the next time a status check is performed. So
	 * if the invocation that is being run by the job gets stuck on something,
	 * like blocking IO or wait(), stop() will not unstuck it.
	 * 
	 * N.B. The JobRunner thread should not be interrupted by any external entity
	 * 
	 * validates the target method up-front
	 * 
	 * @throws IllegalArgumentException
	 *            if target method fails validation (i.e. won't be invocable for
	 *            some reason)
	 */
	public PXJob(Object target, String methodName, Object[] args, int priority)
		throws IllegalArgumentException, NoSuchMethodException
	{
		if ((target != null) && (methodName != null))
		{

			_statusCheck = new StatusCheck();

			PXInvocation anInvocation = createInvocation(
				_statusCheck,
				methodName,
				args);
			anInvocation.validateMethod( target);

			_priority = priority;
			_jobRunner = new JobRunner( target, anInvocation);
			_status = NOT_STARTED;
			_resumeTime = NO_RESUME;

			LOG.debug( this);
		}
		else
		{
			String aMessage = "PXJob() does not accept null target or methodName";
			throw new IllegalArgumentException( aMessage);
		}
	}

	private static PXInvocation createInvocation(
		StatusCheck statusCheck,
		String methodName,
		Object[] args)
	{
		PXInvocation createInvocation = null;

		if (methodName != null)
		{
			int argCount = 1;
			if (args != null)
			{
				argCount += args.length;
			}

			Object[] someArgs = new Object[argCount];

			someArgs[0] = statusCheck;
			if (args != null)
			{
				for (int i = 0; i < args.length; i++)
				{
					someArgs[i + 1] = args[i];
				}
			}

			createInvocation = new PXInvocation( methodName, someArgs);
		}
		return createInvocation;
	}

	/**
	 */
	public synchronized void start() throws IllegalStateException
	{
		if (_status == NOT_STARTED)
		{
			LOG.debug( "starting...");

			StringBuffer aNameBuffer = new StringBuffer();
			String aTargetName = PXObjectUtility.getUnqualifiedClassName( _jobRunner.getTarget());
			String aTargetMethodName = _jobRunner.getInvocation().getMethodName();

			aNameBuffer.append( "PXJob-");
			aNameBuffer.append( aTargetName);
			aNameBuffer.append( "-");
			aNameBuffer.append( aTargetMethodName);

			_thread = new Thread( _jobRunner, aNameBuffer.toString());
			_thread.setPriority( _priority);
			_thread.setDaemon( true);
			_thread.start();
			_status = RUNNING;

			LOG.debug( "started");
		}
		else
		{
			String aMessage = "Job can only be started once";
			throw new IllegalStateException( aMessage);
		}
	}

	/**
	 * suspend indefinitely until a resume is issued
	 */
	public synchronized void suspend() throws IllegalStateException
	{
		if ((_status == RUNNING) || (_status == SUSPENDED))
		{
			LOG.debug( "suspend");

			_status = SUSPENDED;
			_resumeTime = NEVER_RESUME;
		}
		else
		{
			throw new IllegalStateException( "");
		}
	}

	/**
	 * suspend for duration milliseconds. Each successive call, regardless of
	 * current suspension status, resets the resumption time to the longer of the
	 * current resumption time or ( now + duration). In other words, it acts as a
	 * high water mark.
	 */
	public synchronized void suspend(long duration) throws IllegalStateException
	{
		if (duration <= 0)
		{
			throw new IllegalArgumentException( "suspend duration must be > 0");
		}

		if ((_status == RUNNING) || (_status == SUSPENDED))
		{
			LOG.debug( "suspend duration " + duration);

			_status = SUSPENDED;
			_resumeTime = System.currentTimeMillis() + duration;
		}
		else
		{
			throw new IllegalStateException( "");
		}
	}

	/**
	 * call is only valid if the current status is suspended
	 */
	public synchronized void resume() throws IllegalStateException
	{
		if (_status == SUSPENDED)
		{
			LOG.debug( "resume");

			_status = RUNNING;

			synchronized (_statusCheck)
			{
				_statusCheck.notify();
			}
		}
		else
		{
			throw new IllegalStateException( "");
		}
	}

	/**
	 * does nothing if job is already stopped, aborted or done
	 */
	public synchronized void stop() throws IllegalStateException
	{
		if ((_status == RUNNING) || (_status == SUSPENDED))
		{
			LOG.debug( "stopping...");

			_status = STOPPED;

			synchronized (_statusCheck)
			{
				_statusCheck.notify();
			}

			LOG.debug( "notified");
		}
		else
		{
			throw new IllegalStateException( "");
		}
	}

	/**
	 * you can only call this when job is DONE, so you had better check status
	 * first, otherwise IllegalStateException
	 */
	public synchronized Object getReturnValue() throws IllegalStateException
	{
		if (_status != DONE)
		{
			String aMessage = "Job must have status " + DONE
				+ " to call this method";
			throw new IllegalStateException( aMessage);
		}

		return _returnValue;
	}

	/**
	 * you can only call this when job is ABORTED, so you had better check status
	 * first, otherwise IllegalStateException
	 */
	public synchronized Throwable getException() throws IllegalStateException
	{
		if (_status != ABORTED)
		{
			String aMessage = "Job must have status " + ABORTED
				+ " to call this method";
			throw new IllegalStateException( aMessage);
		}

		return _exception;
	}

	public synchronized Status getStatus()
	{
		return _status;
	}

	public synchronized String toString()
	{
		StringBuffer toStringBuffer = new StringBuffer();

		toStringBuffer.append( PXObjectUtility.getUnqualifiedClassName( this));
		toStringBuffer.append( "[");
		toStringBuffer.append( _jobRunner.getInvocation() + ",");
		toStringBuffer.append( _status + ",");
		toStringBuffer.append( _thread + "]");

		return toStringBuffer.toString();
	}

	public class StatusCheck extends Object
	{

		private StatusCheck()
		{
		}

		/**
		 * if the caller might need to clean up before stopping, it should trap
		 * the InterruptedException, clean up, and then rethrow the IE
		 */
		public void check() throws InterruptedException
		{
			// safety check
			if (Thread.currentThread() != _thread)
			{
				throw new IllegalThreadStateException();
			}

			Status status = null;
			long waitDuration = 0;

			//	LOG.debug( "check");

			while (true)
			{
				//LOG.debug( "acquiring lock: ");
				synchronized (PXJob.this)
				{
					status = _status;

					long now = System.currentTimeMillis();

					waitDuration = _resumeTime - now;

					if ((waitDuration <= 0) && (_status == SUSPENDED))
					{
						_status = RUNNING;
						return;
					}
				}

				//LOG.debug( "status: " + status);
				// XXX there is a very small opportunity here for job thread
				// to miss it's resume notify()
				if (status == SUSPENDED)
				{
					synchronized (this)
					{
						LOG.debug( "WAITING");
						this.wait( waitDuration);
						LOG.debug( "done WAITING");
					}
				}
				// no need to do anything here, just sail through
				else if (status == RUNNING)
				{
					return;
				}
				else if (status == STOPPED)
				{
					String aMessage = "status " + status;
					throw new InterruptedException( aMessage);
				}
				else
				{
					throw new IllegalStateException( "");
				}

			}

		}
	}

	private class JobRunner extends Object implements Runnable
	{
		private Object _target;
		private PXInvocation _invocation;

		private JobRunner(Object target, PXInvocation invocation)
		{
			_target = target;
			_invocation = invocation;
		}

		private PXInvocation getInvocation()
		{
			return _invocation;
		}

		private Object getTarget()
		{
			return _target;
		}

		public void run()
		{
			try
			{
				LOG.debug( "invoking: " + _invocation + " on target: " + _target);

				_returnValue = _invocation.invoke( _target);

				LOG.debug( "invocation: " + _invocation + " on target: " + _target
					+ " complete");
			}
			catch (Exception e)
			{
				LOG.debug( "caught exception: " + e);

				if (e instanceof InvocationTargetException)
				{
					Throwable aCause = ExceptionUtils.getRootCause( e);
					if ((aCause instanceof InterruptedException)
						&& (_status == STOPPED))
					{
						LOG.debug( "job: " + this + " stopped");

						return;
					}
					else
					{
						_exception = (Throwable) aCause;
					}
				}
				else
				{
					_exception = e;
				}

				LOG.warn( "job: aborted");
				LOG.warn( _exception);
				_status = ABORTED;
				return;
			}

			LOG.debug( "job: " + this + " done");
			_status = DONE;
		}
	}

	/**
	 * a typesafe enum
	 */
	public static class Status extends Object
	{
		private static final Log LOG = LogFactory.getLog( Status.class);

		private String _stringValue;

		private Status(String stringValue)
		{
			_stringValue = stringValue;
		}

		public String toString()
		{
			return _stringValue;
		}
	}

}

