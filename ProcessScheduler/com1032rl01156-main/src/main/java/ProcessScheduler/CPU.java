package ProcessScheduler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.concurrent.TimeUnit;

/**
 * CPU Thread. Runs a python script from a given PCB.
 *
 */
public class CPU extends Thread {

	/**
	 * Instance fields used in constructor for parsing in other objects
	 */
	private boolean running = true; // if CPU is actively executing a process
	private ProcessControlBlock PCB = null;
	private EventLog log = null;
	private long timeSlice = -1; ///

	public CPU(ProcessControlBlock PCB, EventLog log) {
		this.PCB = PCB;
		this.log = log;
		this.timeSlice = -1; ///
	}
	
	public CPU(ProcessControlBlock PCB, EventLog log, long timeSlice) {
		this.PCB = PCB;
		this.log = log;
		this.timeSlice = timeSlice;
	}

	/**
	 * Run method - Runs a python process when called.
	 * use ProcessBuilder to run a Python process
	 * You should put the current CPU thread to sleep for the time the python script
	 * should run for.
	 * and wait until python script is completed (use waitFor())
	 * store the output of Python script in PCB
	 * record the total execution time
	 * set the state to be 'terminated'
	 * record the number of context switches
	 * Save the PCB output in the EventLog (e.g., P01: Complete, Context Switches:
	 * 0, Output: Sum is 9)
	 * 
	 */
	
	public void run() {
		System.out.println(PCB.getPID() + " Running");
	    this.running = true;
	    long startTime = System.currentTimeMillis();
	    try {
	        PCB.setState(" Running");

	        ProcessBuilder builder = new ProcessBuilder("/usr/bin/python3", PCB.getProcessPath());
	        builder.redirectErrorStream(true);
	        Process process = builder.start();

	        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
	        StringBuilder outputBuilder = new StringBuilder();
	        String line;

	        // If this is a partial run (e.g., RR)
	        if (timeSlice > 0) {
	            Thread.sleep(timeSlice);
	            process.destroy(); // kill the process
	        } else {
	            // Full execution (e.g., FCFS or Priority)
	            Thread.sleep(PCB.getCPUBurstTime());
	            process.waitFor();
	        }

	        while ((line = reader.readLine()) != null) {
	            outputBuilder.append(line).append("\n");
	        }

	        long endTime = System.currentTimeMillis();
	        PCB.setExecutionTime();

	        String newOutput = outputBuilder.toString().trim();
	        String currentOutput = PCB.getOutput() != null ? PCB.getOutput() : "";

	        // Append only if there is new output
	        if (!newOutput.isEmpty()) {
	            PCB.setOutput(currentOutput + (currentOutput.isEmpty() ? "" : "\n") + newOutput);
	        }
	        
	        if (PCB.getContextSwitches() > 0 || timeSlice > 0) {
	        	PCB.incrementContextSwitch();
	        }
	        // Update remaining burst time for RR
	        if (timeSlice > 0 && PCB.getCPUBurstTime() > timeSlice) {
	            PCB.setCPUBurstTime(PCB.getCPUBurstTime() - timeSlice);
	            PCB.setState("ready");
	        } else {
	            PCB.setState("terminated");
	            log.add(PCB.getPID() + ": Complete, Context Switches: " +
	                    PCB.getContextSwitches() + ", Output: " + PCB.getOutput() + " ,Execution time: " +
	                    PCB.getExecutionTime() + "ms");
	        }

	    } catch (Exception e) {
	        PCB.setOutput("Error during execution: " + e.getMessage());
	        PCB.setState("terminated");
	        log.add(PCB.getPID() + ": Failed to execute. Error: " + e.getMessage());
	    } finally {
	        this.running = false;
	    }
	}

	public ProcessControlBlock getPCB() {
		return this.PCB;
	}

	public boolean getRunning() {
		return this.running;
	}

}
