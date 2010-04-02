package org.nuiton.i18n.plugin.parser;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.nuiton.io.SortedProperties;
import org.nuiton.plugin.PluginHelper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * A thread to launch parser on files.
 *
 * @author tchemit <chemit@codelutin.com>
 * @since 1.2
 */
public class ParserThread extends Thread {

    /** Logger */
    private static final Log log = LogFactory.getLog(ParserThread.class);

    /**
     * This is a task to parse a {@link #file}.
     * <p/>
     * The task will be executed in the executor service created in the thread.
     */
    class ParserTask implements Runnable {

        /** the file parser */
        protected final FileParser parser;

        /** the file to parse */
        protected final File file;

        /** starting time */
        protected long startingTime;

        /** ending time */
        protected long endingTime;

        ParserTask(FileParser parser, File file) {
            this.parser = parser;
            this.file = file;
        }

        @Override
        public void run() {
            startingTime = System.nanoTime();
            if (log.isDebugEnabled()) {
                log.debug("starting action for " + file);
            }
            try {

                parser.parseFile(file);

            } catch (IOException e) {
                if (log.isErrorEnabled()) {
                    log.error("could not parse file " + file, e);
                }
            } finally {

                if (log.isDebugEnabled()) {
                    log.debug("ending action for " + file);
                }
                endingTime = System.nanoTime();
            }
        }

        @Override
        public String toString() {
            return super.toString() + " - " + file;
        }

        protected File getFile() {
            return file;
        }

        protected long getDelay() {
            return endingTime - startingTime;
        }

        protected void destroy() {
            parser.destroy();
        }

        @Override
        protected void finalize() throws Throwable {
            super.finalize();
            destroy();
        }

        /**
         * Register the result of the parsing of the {@link #file} after {@link
         * #run()} method was invoked.
         * <p/>
         * This method should be invoked by the executor as an ending hook.
         *
         * @param treatedFiles list of files already treated
         * @param touchedFiles list of files already touched
         * @param result       shared result.
         */
        protected synchronized void registerResult(List<File> treatedFiles,
                                                   List<File> touchedFiles,
                                                   SortedProperties result) {

            try {
                treatedFiles.add(file);
                if (log.isDebugEnabled()) {
                    String delay = PluginHelper.convertTime(getDelay());
                    log.debug("[" + treatedFiles.size() + "] " + file +
                              " in " + delay);
                }

                if (parser.isTouched()) {

                    // mark file as touched
                    touchedFiles.add(file);

                    if (parser.isShowTouchedFiles()) {
                        parser.getLog().info("touch " + file);
                    }
                    if (log.isInfoEnabled()) {
                        String delay = PluginHelper.convertTime(getDelay());
                        log.info("[" + treatedFiles.size() + "] touchs " +
                                 file + " in " + delay);
                    }

                    // merge file result with
                    // merge result
                    result.putAll(parser.getResult());
                }
            } finally {

                // destroy runner
                destroy();

                // release lock2

                synchronized (lock2) {
                    lock2.notifyAll();
                }
            }
        }
    }

    protected final BlockingQueue<ParserTask> tasks;

    /** list of files consumed */
    protected final List<File> treatedFiles;

    /** list of files touched (says having at least one i18n key) */
    protected final List<File> touchedFiles;

    /** the shared result where to merge atomic results */
    protected final SortedProperties result;

    /**
     * object used to lock method {@link #terminatesAndWaits()} until the thread
     * is not fully terminated.
     */
    private final Object lock = new Object();

    /**
     * object used to lock in {@link #run()} until all tasks are consumed after
     * the shutdown of the executor
     */
    private final Object lock2 = new Object();

    /** number of files registred to consume */
    protected int nbFiles;

    public ParserThread(SortedProperties result) {
        super(ParserThread.class.getSimpleName());
        this.result = result;
        tasks = new LinkedBlockingQueue<ParserTask>();
        touchedFiles = new ArrayList<File>();
        treatedFiles = new ArrayList<File>();
    }

    public List<File> getTreatedFiles() {
        return treatedFiles;
    }

    public List<File> getTouchedFiles() {
        return touchedFiles;
    }

    /**
     * Add a file to be consumed.
     *
     * @param parser the parser of the file
     * @param files  files to parse
     */
    public void addFile(FileParser parser, File... files) {

        for (File f : files) {

            nbFiles++;
            if (log.isInfoEnabled()) {
                log.info("[" + nbFiles + "] " + f);
            }
            tasks.offer(new ParserTask(parser, f));
        }
    }

    /**
     * Ask the thread to stop.
     * <p/>
     * It will finish all incoming files (but will not accept more files to
     * parse)
     * <p/>
     * <b>Note:</b> The method does not return until all files are not
     * consumed.
     */
    public void terminatesAndWaits() {

        if (log.isInfoEnabled()) {
            log.info("add terminate runner");
        }
        tasks.offer(new ParserTask(null, null));

        // block until end of service

        if (log.isInfoEnabled()) {
            log.info("block until ends...");
        }

        //TODO-TC20100402 Should test (and use another internal state) to be
        //TODO-TC20100402 sure We have to perform a lock, sometimes it is not
        //TODO-TC20100402 necessary if thread is dead before coming at this point

        synchronized (lock) {
            try {
                lock.wait();
            } catch (InterruptedException e) {
                if (log.isErrorEnabled()) {
                    log.error(e);
                }
            }
        }
        if (nbFiles != treatedFiles.size()) {
            throw new IllegalStateException(
                    "should have " + nbFiles + " files treated, but found " +
                    treatedFiles.size());
        }
        if (log.isDebugEnabled()) {
            log.debug("thread is terminated.");
        }
    }

    /** clean internal state after usage of the thread. */
    public void clear() {
        treatedFiles.clear();
        touchedFiles.clear();
        nbFiles = 0;
    }

    @Override
    public void run() {

        // create pool executor
        ExecutorService executor = createExecutor();

        boolean canQuit = false;

        while (!canQuit) {

            // waiting for a new file to treate
            ParserTask runner;
            try {
                runner = tasks.take();
            } catch (InterruptedException e) {
                if (log.isErrorEnabled()) {
                    log.error(e);
                }
                canQuit = true;
                continue;
            }

            if (runner.getFile() == null) {
                // ask to quit the tread
                if (log.isDebugEnabled()) {
                    log.debug("no more files to treate, wait termination...");
                }
                //FIXME-TC20100402, sleep to make sure that the lock2 is always
                //FIXME-TC20100402 block before the thread is done.
                //FIXME-TC20100402 otherwise, it could ends in a dead-end...
                //TODO Should really use another lock or internal state before
                //TODO doing lock in method terminatesAndWaits

                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    log.error(e);
                }
                canQuit = true;
                continue;
            }

            if (log.isDebugEnabled()) {
                log.debug("consume " + runner);
            }
            executor.execute(runner);

            if (log.isDebugEnabled()) {
                log.debug("after consume " + runner);
            }
        }

        // ask executor to terminate
        executor.shutdown();

        if (nbFiles == 0) {
            // no file consumed
            if (log.isInfoEnabled()) {
                log.info("no file consumed.");
            }
        } else {
            if (log.isInfoEnabled()) {
                log.info("will waits until all files (" + nbFiles +
                         ") are consumed (still " + getFilesToTreate() +
                         " file(s) to consume)");
            }
        }

        // waits end of executor

        canQuit = false;

        while (!canQuit) {

            int treate = getFilesToTreate();

            // can quit if and only if executore is terminated are there is no
            // more files to consume
            // Note : normally, the second is not necessary... 
            canQuit = executor.isTerminated() || treate == 0;

            if (canQuit) {
                continue;
            }

            if (log.isDebugEnabled()) {
                log.debug("waiting end... (still " + treate +
                          " file(s) to consume)");
            }

            // waits a task to be done
            synchronized (lock2) {
                try {
                    lock2.wait();
                } catch (InterruptedException e) {
                    log.error(e);
                    break;
                }
            }
        }

        if (log.isInfoEnabled()) {
            log.info("executor is terminated, will release thread lock.");
        }

        // service was shutdown and terminated, release thread main lock.

        synchronized (lock) {
            lock.notifyAll();
        }

    }

    protected ExecutorService createExecutor() {
        // creates thread factory
        ThreadFactory factory =
                new ThreadFactory() {
                    final ThreadFactory defaultFactory =
                            Executors.defaultThreadFactory();

                    public Thread newThread(Runnable r) {
                        Thread thread =
                                defaultFactory.newThread(r);
                        thread.setName(ParserThread.this + "-" +
                                       thread.getName());
                        return thread;
                    }
                };

        // create pool executor
        ExecutorService executor = new ThreadPoolExecutor(
                8, 10,
                1L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(),
                factory) {

            @Override
            protected void afterExecute(Runnable r, Throwable t) {
                super.afterExecute(r, t);
                ParserTask i18n = (ParserTask) r;
                i18n.registerResult(treatedFiles, touchedFiles, result);
            }
        };
        return executor;
    }

    protected int getFilesToTreate() {
        return nbFiles - treatedFiles.size();
    }

}
