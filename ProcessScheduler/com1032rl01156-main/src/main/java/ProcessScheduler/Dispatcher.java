package ProcessScheduler;

import java.util.Queue;

/**
 * Dispatcher is a thread which checks the readyQueue for a process and
 * dispatches one at a time.
 */
public class Dispatcher implements Runnable {
	/**
	 * Instance fields for accessing ready queue and scheduler object
	 */
	private ProcessControlBlock PCB = null;
	private Queue<ProcessControlBlock> readyQueue = null;
	private Scheduler scheduler = null;
	private boolean dispatched = false; // ensures only one process is dispatched at a time.

	/**Constructor to assign input parameters to instance fields.
	 * @param readyQueue
	 * @param scheduler
	 */
	public Dispatcher(Queue<ProcessControlBlock> readyQueue, Scheduler scheduler) {
		this.readyQueue = readyQueue;
		this.scheduler = scheduler;
	}
	/* run method checks if readyQueue is not empty, 
	* then get the schedular to run the required algorithm
	* you should ensure the ready queue cannot be modified while a PCB object is being dispatched.
	*/
    
    public void run() {
        // Print each process’s initial PCB state (as expected in test)
        for (ProcessControlBlock pcb : scheduler.getLog().getPCBLog()) {
            System.out.println(pcb.printProcessControlBlock());
        }

        while (true) {
            ProcessControlBlock pcb = null;

            synchronized (readyQueue) {
                if (!readyQueue.isEmpty()) {
                    pcb = scheduler.runAlgorithm(); // Gets the next process
                    dispatched = true;
                }
            }

            if (pcb != null) {
                CPU cpu;

                // Round Robin: respect quantum
                if (scheduler.getAlgorithm().equalsIgnoreCase("RR") &&
                    pcb.getCPUBurstTime() > scheduler.getQuantum()) {

                    System.out.println(pcb.getPID() + ": Running");
                    System.out.println(pcb.getPID() + ": Quantum exceeded");

                    cpu = new CPU(pcb, scheduler.getLog(), scheduler.getQuantum());
                } else {
                    System.out.println(pcb.getPID() + ": Running");
                    cpu = new CPU(pcb, scheduler.getLog());
                }

                cpu.start();
                try {
                    cpu.join(); // Wait for this process to finish or pause
                } catch (InterruptedException e) {
                    System.err.println("Dispatcher interrupted while waiting: " + e.getMessage());
                }

                dispatched = false;
            }

            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                System.err.println("Dispatcher sleep interrupted: " + e.getMessage());
            }

            if (readyQueue.isEmpty() && !dispatched) {
                break;
            }
        }
    }

	public ProcessControlBlock getPCB() {
		return this.PCB;
	}

	public void setDispatched(boolean cpuBusy) {
		this.dispatched = cpuBusy;
	}

	public boolean getDispatched() {
		return this.dispatched;
	}

}
