import React, { useState, useEffect, useRef } from 'react';

// Enum-like Constants
const Priority = {
  LOW: 'LOW',
  MEDIUM: 'MEDIUM',
  HIGH: 'HIGH'
};

const ServiceStatus = {
  QUEUED: 'QUEUED',
  IN_PROGRESS: 'IN_PROGRESS',
  READY: 'READY',
  DELIVERED: 'DELIVERED'
};

const CaptureSlot = {
  FRONT: 'FRONT',
  BACK: 'BACK',
  NUMBER_PLATE: 'NUMBER_PLATE',
  DRIVER: 'DRIVER'
};

// Initial Mock Entries (matching Android app)
const MOCK_ENTRIES = [
  {
    id: '1',
    licensePlate: 'MH-12-AB-1234',
    makeModel: 'Tesla Model 3',
    fuelType: 'EV',
    odometer: '12000',
    ownerName: 'John Doe',
    ownerPhone: '+91 98765 43210',
    ownerEmail: 'john@example.com',
    issueDescription: 'Brake pads replacement and full checkup',
    priority: Priority.HIGH,
    assignedMechanic: 'Alex Rivera',
    scheduledDate: '2026-06-26T10:00',
    status: ServiceStatus.IN_PROGRESS,
    checkInTime: Date.now() - 4 * 3600 * 1000,
    frontImage: null,
    backImage: null,
    numberPlateImage: null,
    driverImage: null
  },
  {
    id: '2',
    licensePlate: 'KA-05-CD-5678',
    makeModel: 'Honda Civic',
    fuelType: 'Petrol',
    odometer: '45000',
    ownerName: 'Alice Smith',
    ownerPhone: '+91 98123 45678',
    ownerEmail: 'alice@example.com',
    issueDescription: 'Periodic engine oil change and filter replacement',
    priority: Priority.MEDIUM,
    assignedMechanic: 'Marcus Brody',
    scheduledDate: '2026-06-25T14:30',
    status: ServiceStatus.READY,
    checkInTime: Date.now() - 24 * 3600 * 1000,
    frontImage: null,
    backImage: null,
    numberPlateImage: null,
    driverImage: null
  },
  {
    id: '3',
    licensePlate: 'DL-03-EF-9012',
    makeModel: 'Toyota Prius',
    fuelType: 'Hybrid',
    odometer: '89000',
    ownerName: 'Bob Johnson',
    ownerPhone: '+91 97123 89012',
    ownerEmail: 'bob@example.com',
    issueDescription: 'AC cooling issue and check engine light diagnosis',
    priority: Priority.LOW,
    assignedMechanic: 'Sarah Connor',
    scheduledDate: '2026-06-27T11:15',
    status: ServiceStatus.QUEUED,
    checkInTime: Date.now() - 1 * 3600 * 1000,
    frontImage: null,
    backImage: null,
    numberPlateImage: null,
    driverImage: null
  }
];

export default function App() {
  // Navigation: 'DASHBOARD' | 'ENTRY_FORM' | 'DETAILS'
  const [currentScreen, setCurrentScreen] = useState('DASHBOARD');
  
  // Application Data State
  const [entries, setEntries] = useState([]);
  const [selectedEntry, setSelectedEntry] = useState(null);
  
  // Dashboard Filtering & Search
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState(null); // null means 'All'
  
  // Camera & Image States
  const [activeSlot, setActiveSlot] = useState(null);
  const [showCamera, setShowCamera] = useState(false);
  const [previewImage, setPreviewImage] = useState(null); // base64 string
  const [cameraError, setCameraError] = useState(false);
  
  // Form Submission States
  const [formErrors, setFormErrors] = useState({});
  const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

  // References for camera
  const videoRef = useRef(null);
  const streamRef = useRef(null);
  const fileInputRef = useRef(null);

  // Load entries from LocalStorage on mount
  useEffect(() => {
    let localData = localStorage.getItem('shiva_automotive_entries');
    if (!localData) {
      localData = localStorage.getItem('gearhead_entries');
    }
    if (localData) {
      try {
        setEntries(JSON.parse(localData));
      } catch (e) {
        console.error("Failed to parse local entries, seeding mock data.", e);
        setEntries(MOCK_ENTRIES);
        localStorage.setItem('shiva_automotive_entries', JSON.stringify(MOCK_ENTRIES));
      }
    } else {
      setEntries(MOCK_ENTRIES);
      localStorage.setItem('shiva_automotive_entries', JSON.stringify(MOCK_ENTRIES));
    }
  }, []);

  // Sync state to LocalStorage
  const saveToLocalStorage = (updatedEntries) => {
    setEntries(updatedEntries);
    localStorage.setItem('shiva_automotive_entries', JSON.stringify(updatedEntries));
  };

  // Helper to get slot label
  const getSlotLabel = (slot) => {
    switch(slot) {
      case CaptureSlot.FRONT: return 'Front View';
      case CaptureSlot.BACK: return 'Rear View';
      case CaptureSlot.NUMBER_PLATE: return 'License Plate';
      case CaptureSlot.DRIVER: return 'Driver Photo';
      default: return '';
    }
  };

  // Helper to format date
  const formatDate = (isoString) => {
    if (!isoString) return 'Not Scheduled';
    const date = new Date(isoString);
    return date.toLocaleString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      hour12: true
    });
  };

  // Statistics
  const totalCount = entries.length;
  const queuedCount = entries.filter(e => e.status === ServiceStatus.QUEUED).length;
  const workingCount = entries.filter(e => e.status === ServiceStatus.IN_PROGRESS).length;
  const readyCount = entries.filter(e => e.status === ServiceStatus.READY).length;

  // Filtered entries for Dashboard
  const filteredEntries = entries.filter(entry => {
    const matchesSearch = 
      entry.licensePlate.toLowerCase().includes(searchQuery.toLowerCase()) ||
      entry.makeModel.toLowerCase().includes(searchQuery.toLowerCase()) ||
      entry.ownerName.toLowerCase().includes(searchQuery.toLowerCase()) ||
      entry.ownerPhone.includes(searchQuery);

    const matchesStatus = statusFilter ? entry.status === statusFilter : true;
    return matchesSearch && matchesStatus;
  });

  // Handle saving new entry from form
  const handleSaveEntry = (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    
    const plate = formData.get('licensePlate').trim().toUpperCase();
    const model = formData.get('makeModel').trim();
    const owner = formData.get('ownerName').trim();
    const phone = formData.get('ownerPhone').trim();
    const issue = formData.get('issueDescription').trim();
    
    // Simple Validation
    const errors = {};
    if (!plate) errors.licensePlate = 'License plate is required';
    if (!model) errors.makeModel = 'Vehicle model is required';
    if (!owner) errors.ownerName = 'Owner name is required';
    if (!phone) errors.ownerPhone = 'Owner phone is required';
    if (!issue) errors.issueDescription = 'Issue description is required';

    if (Object.keys(errors).length > 0) {
      setFormErrors(errors);
      return;
    }

    const newEntry = {
      id: Date.now().toString(),
      licensePlate: plate,
      makeModel: model,
      fuelType: formData.get('fuelType'),
      odometer: formData.get('odometer') || 'N/A',
      ownerName: owner,
      ownerPhone: phone,
      ownerEmail: formData.get('ownerEmail') || 'N/A',
      issueDescription: issue,
      priority: formData.get('priority'),
      assignedMechanic: formData.get('assignedMechanic') || 'Unassigned',
      scheduledDate: formData.get('scheduledDate'),
      status: ServiceStatus.QUEUED,
      checkInTime: Date.now(),
      frontImage: null,
      backImage: null,
      numberPlateImage: null,
      driverImage: null
    };

    const updated = [newEntry, ...entries];
    saveToLocalStorage(updated);
    setFormErrors({});
    setCurrentScreen('DASHBOARD');
  };

  // Update Service Status inside details screen
  const handleStatusChange = (newStatus) => {
    if (!selectedEntry) return;
    const updated = entries.map(item => {
      if (item.id === selectedEntry.id) {
        const copy = { ...item, status: newStatus };
        setSelectedEntry(copy); // update local detail view
        return copy;
      }
      return item;
    });
    saveToLocalStorage(updated);
  };

  // Delete workshop entry
  const handleDeleteEntry = () => {
    if (!selectedEntry) return;
    const updated = entries.filter(item => item.id !== selectedEntry.id);
    saveToLocalStorage(updated);
    setSelectedEntry(null);
    setShowDeleteConfirm(false);
    setCurrentScreen('DASHBOARD');
  };

  // Handle starting camera stream
  const startCamera = async (slot) => {
    setActiveSlot(slot);
    setCameraError(false);
    
    // Check if getUserMedia is supported
    if (navigator.mediaDevices && navigator.mediaDevices.getUserMedia) {
      setShowCamera(true);
      // Wait for DOM update so videoRef is bound
      setTimeout(async () => {
        try {
          const stream = await navigator.mediaDevices.getUserMedia({
            video: { facingMode: 'environment' }, // request back camera on phones
            audio: false
          });
          streamRef.current = stream;
          if (videoRef.current) {
            videoRef.current.srcObject = stream;
          }
        } catch (err) {
          console.error("Camera access error, fallback to file upload: ", err);
          setCameraError(true);
        }
      }, 100);
    } else {
      // Direct Fallback to input file capture
      triggerFileCapture();
    }
  };

  // Stop camera stream
  const stopCamera = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop());
      streamRef.current = null;
    }
    setShowCamera(false);
    setActiveSlot(null);
  };

  // Capture image snapshot from video track
  const capturePhoto = () => {
    if (!videoRef.current || !selectedEntry || !activeSlot) return;

    const video = videoRef.current;
    const canvas = document.createElement('canvas');
    canvas.width = video.videoWidth || 640;
    canvas.height = video.videoHeight || 480;

    const ctx = canvas.getContext('2d');
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height);

    const dataUrl = canvas.toDataURL('image/jpeg', 0.8);
    saveImageToSlot(activeSlot, dataUrl);
    stopCamera();
  };

  // Save base64 image data URL to active entry slot
  const saveImageToSlot = (slot, dataUrl) => {
    const updated = entries.map(item => {
      if (item.id === selectedEntry.id) {
        const updatedItem = { ...item };
        if (slot === CaptureSlot.FRONT) updatedItem.frontImage = dataUrl;
        if (slot === CaptureSlot.BACK) updatedItem.backImage = dataUrl;
        if (slot === CaptureSlot.NUMBER_PLATE) updatedItem.numberPlateImage = dataUrl;
        if (slot === CaptureSlot.DRIVER) updatedItem.driverImage = dataUrl;
        
        setSelectedEntry(updatedItem);
        return updatedItem;
      }
      return item;
    });
    saveToLocalStorage(updated);
  };

  // Clear specific image slot
  const clearImageSlot = (e, slot) => {
    e.stopPropagation(); // prevent opening preview
    if (!selectedEntry) return;

    const updated = entries.map(item => {
      if (item.id === selectedEntry.id) {
        const updatedItem = { ...item };
        if (slot === CaptureSlot.FRONT) updatedItem.frontImage = null;
        if (slot === CaptureSlot.BACK) updatedItem.backImage = null;
        if (slot === CaptureSlot.NUMBER_PLATE) updatedItem.numberPlateImage = null;
        if (slot === CaptureSlot.DRIVER) updatedItem.driverImage = null;
        
        setSelectedEntry(updatedItem);
        return updatedItem;
      }
      return item;
    });
    saveToLocalStorage(updated);
  };

  // Trigger hidden input[type="file" capture="environment"]
  const triggerFileCapture = () => {
    if (fileInputRef.current) {
      fileInputRef.current.click();
    }
  };

  // Handle uploaded file or native camera capture fallback
  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (file && activeSlot) {
      const reader = new FileReader();
      reader.onloadend = () => {
        saveImageToSlot(activeSlot, reader.result);
        stopCamera();
      };
      reader.readAsDataURL(file);
    }
  };

  return (
    <>
      {/* Sticky App Header */}
      <header className="app-header">
        <div className="header-content">
          {currentScreen !== 'DASHBOARD' && (
            <button className="back-btn" onClick={() => {
              setFormErrors({});
              setCurrentScreen('DASHBOARD');
            }}>
              ←
            </button>
          )}
          <div className="header-icon">🔧</div>
          <div className="header-title-group">
            <h1>Shiva Automotive</h1>
            <p>Service Log & Dashboard</p>
          </div>
          {currentScreen === 'DETAILS' && (
            <button className="delete-btn" onClick={() => setShowDeleteConfirm(true)} style={{ marginLeft: 'auto' }}>
              🗑️
            </button>
          )}
        </div>
      </header>

      {/* Main App Container */}
      <main className="app-container">

        {/* SCREEN 1: DASHBOARD */}
        {currentScreen === 'DASHBOARD' && (
          <div className="view-container">
            {/* Stats Grid */}
            <div className="stats-grid">
              <div className={`stat-card ${statusFilter === null ? 'active-stat' : ''}`} onClick={() => setStatusFilter(null)}>
                <span className="stat-title">Total</span>
                <span className="stat-value">{totalCount}</span>
              </div>
              <div className={`stat-card ${statusFilter === ServiceStatus.QUEUED ? 'active-stat' : ''}`} onClick={() => setStatusFilter(ServiceStatus.QUEUED)}>
                <span className="stat-title">Queued</span>
                <span className="stat-value">{queuedCount}</span>
              </div>
              <div className={`stat-card ${statusFilter === ServiceStatus.IN_PROGRESS ? 'active-stat' : ''}`} onClick={() => setStatusFilter(ServiceStatus.IN_PROGRESS)}>
                <span className="stat-title">Working</span>
                <span className="stat-value">{workingCount}</span>
              </div>
              <div className={`stat-card ${statusFilter === ServiceStatus.READY ? 'active-stat' : ''}`} onClick={() => setStatusFilter(ServiceStatus.READY)}>
                <span className="stat-title">Ready</span>
                <span className="stat-value">{readyCount}</span>
              </div>
            </div>

            {/* Search Input */}
            <div className="search-container">
              <span className="search-icon">🔍</span>
              <input 
                type="text" 
                className="search-input" 
                placeholder="Search plate, model, driver..." 
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
            </div>

            {/* Filter Chips Scroll Row */}
            <div className="filter-row">
              <button 
                className={`filter-chip ${statusFilter === null ? 'active-chip' : ''}`} 
                onClick={() => setStatusFilter(null)}
              >
                All
              </button>
              <button 
                className={`filter-chip ${statusFilter === ServiceStatus.QUEUED ? 'active-chip' : ''}`} 
                onClick={() => setStatusFilter(ServiceStatus.QUEUED)}
              >
                Queued
              </button>
              <button 
                className={`filter-chip ${statusFilter === ServiceStatus.IN_PROGRESS ? 'active-chip' : ''}`} 
                onClick={() => setStatusFilter(ServiceStatus.IN_PROGRESS)}
              >
                Working
              </button>
              <button 
                className={`filter-chip ${statusFilter === ServiceStatus.READY ? 'active-chip' : ''}`} 
                onClick={() => setStatusFilter(ServiceStatus.READY)}
              >
                Ready
              </button>
              <button 
                className={`filter-chip ${statusFilter === ServiceStatus.DELIVERED ? 'active-chip' : ''}`} 
                onClick={() => setStatusFilter(ServiceStatus.DELIVERED)}
              >
                Done
              </button>
            </div>

            {/* Entries List */}
            {filteredEntries.length > 0 ? (
              <div className="entries-list">
                {filteredEntries.map(entry => {
                  // Count images uploaded
                  const imageCount = [entry.frontImage, entry.backImage, entry.numberPlateImage, entry.driverImage].filter(Boolean).length;
                  
                  return (
                    <div 
                      key={entry.id} 
                      className="entry-card"
                      onClick={() => {
                        setSelectedEntry(entry);
                        setCurrentScreen('DETAILS');
                      }}
                    >
                      <div className="card-header">
                        <div className="card-title-block">
                          <h3>{entry.makeModel}</h3>
                          <p>{entry.licensePlate}</p>
                        </div>
                        <span className={`badge ${
                          entry.status === ServiceStatus.QUEUED ? 'status-queued' :
                          entry.status === ServiceStatus.IN_PROGRESS ? 'status-working' :
                          entry.status === ServiceStatus.READY ? 'status-ready' : 'status-done'
                        }`}>
                          {entry.status === ServiceStatus.QUEUED ? 'Queued' :
                           entry.status === ServiceStatus.IN_PROGRESS ? 'Working' :
                           entry.status === ServiceStatus.READY ? 'Ready' : 'Done'}
                        </span>
                      </div>
                      <div className="card-body">
                        <div style={{ display: 'flex', gap: '8px', marginBottom: '6px' }}>
                          <span className={`badge ${
                            entry.priority === Priority.LOW ? 'priority-low' :
                            entry.priority === Priority.MEDIUM ? 'priority-medium' : 'priority-high'
                          }`}>
                            {entry.priority}
                          </span>
                        </div>
                        <p className="card-issue">{entry.issueDescription}</p>
                      </div>
                      <div className="card-footer">
                        <div className="card-meta-item">
                          👤 {entry.ownerName}
                        </div>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                          {imageCount > 0 && (
                            <div className="card-images-indicator">
                              {Array.from({ length: imageCount }).map((_, idx) => (
                                <span key={idx} className="dot-indicator"></span>
                              ))}
                              <span style={{ color: 'var(--text-secondary)', marginLeft: '2px' }}>📷 {imageCount}</span>
                            </div>
                          )}
                          <span className="card-meta-item">📅 {entry.scheduledDate ? entry.scheduledDate.replace('T', ' ') : 'N/A'}</span>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            ) : (
              <div className="empty-state">
                <span className="empty-icon">🚗</span>
                <h3 className="empty-title">No entries found</h3>
                <p className="empty-desc">Try search terms or adjust filters, or create a new workshop job.</p>
              </div>
            )}

            {/* Floating Action Button (FAB) */}
            <button className="fab" onClick={() => setCurrentScreen('ENTRY_FORM')}>
              +
            </button>
          </div>
        )}

        {/* SCREEN 2: ENTRY FORM */}
        {currentScreen === 'ENTRY_FORM' && (
          <div className="view-container">
            <h2 style={{ fontSize: '20px', fontWeight: '700', marginBottom: '16px' }}>New Workshop Entry</h2>
            
            <form onSubmit={handleSaveEntry}>
              
              {/* SECTION 1: VEHICLE */}
              <div className="form-section-header">🚗 Vehicle Specifications</div>
              
              <div className="form-group">
                <label>License Plate*</label>
                <input 
                  type="text" 
                  name="licensePlate" 
                  className={`form-input ${formErrors.licensePlate ? 'input-error' : ''}`}
                  placeholder="e.g. MH-12-AB-1234"
                  onChange={() => {
                    if (formErrors.licensePlate) {
                      setFormErrors(prev => {
                        const copy = { ...prev };
                        delete copy.licensePlate;
                        return copy;
                      });
                    }
                  }}
                />
                {formErrors.licensePlate && <span className="error-text">{formErrors.licensePlate}</span>}
              </div>

              <div className="form-row-2">
                <div className="form-group">
                  <label>Make & Model*</label>
                  <input 
                    type="text" 
                    name="makeModel" 
                    className={`form-input ${formErrors.makeModel ? 'input-error' : ''}`}
                    placeholder="e.g. Tesla Model 3"
                    onChange={() => {
                      if (formErrors.makeModel) {
                        setFormErrors(prev => {
                          const copy = { ...prev };
                          delete copy.makeModel;
                          return copy;
                        });
                      }
                    }}
                  />
                  {formErrors.makeModel && <span className="error-text">{formErrors.makeModel}</span>}
                </div>
                
                <div className="form-group">
                  <label>Odometer Reading (km)</label>
                  <input 
                    type="number" 
                    name="odometer" 
                    className="form-input" 
                    placeholder="e.g. 24500"
                  />
                </div>
              </div>

              <div className="form-group">
                <label style={{ marginBottom: '6px' }}>Fuel Type</label>
                <div className="fuel-selector">
                  <UnifiedFuelSelector />
                </div>
              </div>

              {/* SECTION 2: OWNER */}
              <div className="form-section-header">👤 Driver / Owner Details</div>
              
              <div className="form-group">
                <label>Owner Full Name*</label>
                <input 
                  type="text" 
                  name="ownerName" 
                  className={`form-input ${formErrors.ownerName ? 'input-error' : ''}`}
                  placeholder="e.g. John Doe"
                  onChange={() => {
                    if (formErrors.ownerName) {
                      setFormErrors(prev => {
                        const copy = { ...prev };
                        delete copy.ownerName;
                        return copy;
                      });
                    }
                  }}
                />
                {formErrors.ownerName && <span className="error-text">{formErrors.ownerName}</span>}
              </div>

              <div className="form-row-2">
                <div className="form-group">
                  <label>Phone Number*</label>
                  <input 
                    type="tel" 
                    name="ownerPhone" 
                    className={`form-input ${formErrors.ownerPhone ? 'input-error' : ''}`}
                    placeholder="e.g. +91 98765 43210"
                    onChange={() => {
                      if (formErrors.ownerPhone) {
                        setFormErrors(prev => {
                          const copy = { ...prev };
                          delete copy.ownerPhone;
                          return copy;
                        });
                      }
                    }}
                  />
                  {formErrors.ownerPhone && <span className="error-text">{formErrors.ownerPhone}</span>}
                </div>
                
                <div className="form-group">
                  <label>Email Address</label>
                  <input 
                    type="email" 
                    name="ownerEmail" 
                    className="form-input" 
                    placeholder="e.g. john@example.com"
                  />
                </div>
              </div>

              {/* SECTION 3: WORK DETAILS */}
              <div className="form-section-header">🔧 Job Specifications</div>
              
              <div className="form-group">
                <label>Issue Description*</label>
                <textarea 
                  name="issueDescription" 
                  className={`form-textarea ${formErrors.issueDescription ? 'input-error' : ''}`}
                  rows="3"
                  placeholder="Describe the complaint/issue in detail..."
                  onChange={() => {
                    if (formErrors.issueDescription) {
                      setFormErrors(prev => {
                        const copy = { ...prev };
                        delete copy.issueDescription;
                        return copy;
                      });
                    }
                  }}
                />
                {formErrors.issueDescription && <span className="error-text">{formErrors.issueDescription}</span>}
              </div>

              <div className="form-group">
                <label style={{ marginBottom: '6px' }}>Service Priority</label>
                <UnifiedPrioritySelector />
              </div>

              <div className="form-row-2">
                <div className="form-group">
                  <label>Assigned Mechanic</label>
                  <input 
                    type="text" 
                    name="assignedMechanic" 
                    className="form-input" 
                    placeholder="e.g. Alex Rivera"
                  />
                </div>
                
                <div className="form-group">
                  <label>Scheduled Date & Time</label>
                  <input 
                    type="datetime-local" 
                    name="scheduledDate" 
                    className="form-input"
                  />
                </div>
              </div>

              <div className="form-actions">
                <button type="button" className="btn btn-secondary" onClick={() => {
                  setFormErrors({});
                  setCurrentScreen('DASHBOARD');
                }}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Save Job Card
                </button>
              </div>
            </form>
          </div>
        )}

        {/* SCREEN 3: DETAILS */}
        {currentScreen === 'DETAILS' && selectedEntry && (
          <div className="view-container">
            {/* Status Picker Section */}
            <div className="status-picker-section">
              <span className="section-label">Update Service Status</span>
              <div className="status-picker-grid">
                <button 
                  className={`status-picker-option ${selectedEntry.status === ServiceStatus.QUEUED ? 'active queued' : ''}`}
                  onClick={() => handleStatusChange(ServiceStatus.QUEUED)}
                >
                  Queued
                </button>
                <button 
                  className={`status-picker-option ${selectedEntry.status === ServiceStatus.IN_PROGRESS ? 'active working' : ''}`}
                  onClick={() => handleStatusChange(ServiceStatus.IN_PROGRESS)}
                >
                  Working
                </button>
                <button 
                  className={`status-picker-option ${selectedEntry.status === ServiceStatus.READY ? 'active ready' : ''}`}
                  onClick={() => handleStatusChange(ServiceStatus.READY)}
                >
                  Ready
                </button>
                <button 
                  className={`status-picker-option ${selectedEntry.status === ServiceStatus.DELIVERED ? 'active done' : ''}`}
                  onClick={() => handleStatusChange(ServiceStatus.DELIVERED)}
                >
                  Done
                </button>
              </div>
            </div>

            {/* Premium Job Card Details Sheet */}
            <div className="details-sheet">
              <div className="sheet-header">
                <span className="badge priority-high" style={{
                  background: selectedEntry.priority === Priority.LOW ? 'var(--priority-low-bg)' :
                              selectedEntry.priority === Priority.MEDIUM ? 'var(--priority-medium-bg)' : 'var(--priority-high-bg)',
                  color: selectedEntry.priority === Priority.LOW ? 'var(--priority-low-text)' :
                         selectedEntry.priority === Priority.MEDIUM ? 'var(--priority-medium-text)' : 'var(--priority-high-text)'
                }}>
                  {selectedEntry.priority} PRIORITY
                </span>
                <span className="sheet-id">ID: #{selectedEntry.id}</span>
              </div>

              <div className="sheet-grid">
                <div className="sheet-field">
                  <span className="field-label">License Plate</span>
                  <span className="field-value highlight-plate">{selectedEntry.licensePlate}</span>
                </div>
                <div className="sheet-field">
                  <span className="field-label">Vehicle Model</span>
                  <span className="field-value">{selectedEntry.makeModel}</span>
                </div>

                <div className="sheet-field">
                  <span className="field-label">Fuel Type</span>
                  <span className="field-value">{selectedEntry.fuelType}</span>
                </div>
                <div className="sheet-field">
                  <span className="field-label">Odometer Reading</span>
                  <span className="field-value">{selectedEntry.odometer} km</span>
                </div>

                <div className="sheet-field">
                  <span className="field-label">Owner Name</span>
                  <span className="field-value">{selectedEntry.ownerName}</span>
                </div>
                <div className="sheet-field">
                  <span className="field-label">Phone Number</span>
                  <span className="field-value">{selectedEntry.ownerPhone}</span>
                </div>

                <div className="sheet-field sheet-full-width">
                  <span className="field-label">Email Address</span>
                  <span className="field-value">{selectedEntry.ownerEmail}</span>
                </div>

                <div className="sheet-field sheet-full-width">
                  <span className="field-label">Assigned Mechanic</span>
                  <span className="field-value">👨‍🔧 {selectedEntry.assignedMechanic}</span>
                </div>

                <div className="sheet-field">
                  <span className="field-label">Scheduled Date</span>
                  <span className="field-value">{formatDate(selectedEntry.scheduledDate)}</span>
                </div>
                <div className="sheet-field">
                  <span className="field-label">Check-In Time</span>
                  <span className="field-value">{new Date(selectedEntry.checkInTime).toLocaleDateString()} {new Date(selectedEntry.checkInTime).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}</span>
                </div>

                <div className="sheet-field sheet-full-width">
                  <span className="field-label">Issue Complaint</span>
                  <div className="issue-box">{selectedEntry.issueDescription}</div>
                </div>
              </div>
            </div>

            {/* Media Upload Documentation Section */}
            <span className="section-label">📷 Vehicle Photographic Record</span>
            <div className="media-slots-grid">
              
              {/* Front Slot */}
              <div 
                className="media-slot-card"
                onClick={() => selectedEntry.frontImage ? setPreviewImage({ label: 'Front View', url: selectedEntry.frontImage }) : startCamera(CaptureSlot.FRONT)}
              >
                {selectedEntry.frontImage ? (
                  <>
                    <img src={selectedEntry.frontImage} alt="Front view" className="media-slot-img" />
                    <div className="media-slot-overlay">
                      <button className="overlay-btn view" onClick={(e) => {
                        e.stopPropagation();
                        setPreviewImage({ label: 'Front View', url: selectedEntry.frontImage });
                      }}>View</button>
                      <button className="overlay-btn delete" onClick={(e) => clearImageSlot(e, CaptureSlot.FRONT)}>Delete</button>
                    </div>
                  </>
                ) : (
                  <>
                    <span className="media-slot-icon">🚗</span>
                    <span className="media-slot-label">Front View</span>
                  </>
                )}
              </div>

              {/* Rear Slot */}
              <div 
                className="media-slot-card"
                onClick={() => selectedEntry.backImage ? setPreviewImage({ label: 'Rear View', url: selectedEntry.backImage }) : startCamera(CaptureSlot.BACK)}
              >
                {selectedEntry.backImage ? (
                  <>
                    <img src={selectedEntry.backImage} alt="Rear view" className="media-slot-img" />
                    <div className="media-slot-overlay">
                      <button className="overlay-btn view" onClick={(e) => {
                        e.stopPropagation();
                        setPreviewImage({ label: 'Rear View', url: selectedEntry.backImage });
                      }}>View</button>
                      <button className="overlay-btn delete" onClick={(e) => clearImageSlot(e, CaptureSlot.BACK)}>Delete</button>
                    </div>
                  </>
                ) : (
                  <>
                    <span className="media-slot-icon">🍑</span>
                    <span className="media-slot-label">Rear View</span>
                  </>
                )}
              </div>

              {/* Plate Slot */}
              <div 
                className="media-slot-card"
                onClick={() => selectedEntry.numberPlateImage ? setPreviewImage({ label: 'License Plate', url: selectedEntry.numberPlateImage }) : startCamera(CaptureSlot.NUMBER_PLATE)}
              >
                {selectedEntry.numberPlateImage ? (
                  <>
                    <img src={selectedEntry.numberPlateImage} alt="Number plate" className="media-slot-img" />
                    <div className="media-slot-overlay">
                      <button className="overlay-btn view" onClick={(e) => {
                        e.stopPropagation();
                        setPreviewImage({ label: 'License Plate', url: selectedEntry.numberPlateImage });
                      }}>View</button>
                      <button className="overlay-btn delete" onClick={(e) => clearImageSlot(e, CaptureSlot.NUMBER_PLATE)}>Delete</button>
                    </div>
                  </>
                ) : (
                  <>
                    <span className="media-slot-icon">🆔</span>
                    <span className="media-slot-label">License Plate</span>
                  </>
                )}
              </div>

              {/* Driver Slot */}
              <div 
                className="media-slot-card"
                onClick={() => selectedEntry.driverImage ? setPreviewImage({ label: 'Driver Photo', url: selectedEntry.driverImage }) : startCamera(CaptureSlot.DRIVER)}
              >
                {selectedEntry.driverImage ? (
                  <>
                    <img src={selectedEntry.driverImage} alt="Driver" className="media-slot-img" />
                    <div className="media-slot-overlay">
                      <button className="overlay-btn view" onClick={(e) => {
                        e.stopPropagation();
                        setPreviewImage({ label: 'Driver Photo', url: selectedEntry.driverImage });
                      }}>View</button>
                      <button className="overlay-btn delete" onClick={(e) => clearImageSlot(e, CaptureSlot.DRIVER)}>Delete</button>
                    </div>
                  </>
                ) : (
                  <>
                    <span className="media-slot-icon">👤</span>
                    <span className="media-slot-label">Driver Photo</span>
                  </>
                )}
              </div>
            </div>
          </div>
        )}

      </main>

      {/* MODAL 1: CONFIRM DELETE */}
      {showDeleteConfirm && (
        <div className="modal-overlay">
          <div className="dialog-box">
            <h3 className="dialog-title">Delete Workshop Entry</h3>
            <p className="dialog-text">Are you sure you want to remove this vehicle entry ({selectedEntry?.licensePlate}) from the workshop logs? This action cannot be undone.</p>
            <div className="dialog-actions">
              <button className="dialog-btn cancel" onClick={() => setShowDeleteConfirm(false)}>
                Cancel
              </button>
              <button className="dialog-btn confirm" onClick={handleDeleteEntry}>
                Delete
              </button>
            </div>
          </div>
        </div>
      )}

      {/* MODAL 2: IN-APP CAMERA OVERLAY */}
      {showCamera && (
        <div className="modal-overlay">
          <div className="camera-box">
            <div className="camera-header">
              <span className="camera-title">Capture {getSlotLabel(activeSlot)}</span>
              <button className="camera-close-btn" onClick={stopCamera}>×</button>
            </div>
            
            <div className="camera-stream-container">
              {cameraError ? (
                <div style={{ color: '#fff', textAlign: 'center', padding: '20px' }}>
                  <p style={{ marginBottom: '14px', fontSize: '14px' }}>Camera streaming blocked or not supported on this browser context.</p>
                  <button className="btn btn-primary" onClick={triggerFileCapture}>
                    Take Photo / Choose File
                  </button>
                </div>
              ) : (
                <>
                  <video 
                    ref={videoRef} 
                    autoPlay 
                    playsInline 
                    className="camera-video"
                  ></video>
                  <div className="camera-reticle"></div>
                </>
              )}
            </div>

            <div className="camera-controls">
              {!cameraError && (
                <button className="capture-trigger-btn" onClick={capturePhoto} title="Capture Image"></button>
              )}
              {/* Fallback button when stream is alive but user prefers direct native prompt */}
              {!cameraError && (
                <button 
                  type="button" 
                  onClick={triggerFileCapture} 
                  style={{
                    position: 'absolute', 
                    right: '20px', 
                    background: 'rgba(255,255,255,0.1)', 
                    border: '1px solid rgba(255,255,255,0.2)',
                    borderRadius: '8px', 
                    color: '#fff', 
                    fontSize: '11px', 
                    padding: '8px 12px',
                    cursor: 'pointer'
                  }}
                >
                  Files/Native
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* MODAL 3: PHOTO PREVIEW OVERLAY */}
      {previewImage && (
        <div className="modal-overlay" onClick={() => setPreviewImage(null)}>
          <div className="preview-modal" onClick={(e) => e.stopPropagation()}>
            <div className="preview-header">
              <span className="preview-title">{previewImage.label} Preview</span>
              <button className="preview-close" onClick={() => setPreviewImage(null)}>×</button>
            </div>
            <div className="preview-img-container">
              <img src={previewImage.url} alt="Large preview" className="preview-img" />
            </div>
          </div>
        </div>
      )}

      {/* HIDDEN MOBILE CAMERA FALLBACK FILE INPUT */}
      <div className="file-upload-fallback-wrapper">
        <input 
          type="file" 
          ref={fileInputRef} 
          accept="image/*" 
          capture="environment" 
          onChange={handleFileChange}
        />
      </div>
    </>
  );
}

// React State helper for fuel type selector in form
function UnifiedFuelSelector() {
  const [selected, setSelected] = useState('Petrol');
  return (
    <>
      <input type="hidden" name="fuelType" value={selected} />
      <div style={{ display: 'contents' }}>
        {['Petrol', 'Diesel', 'EV', 'Hybrid'].map(type => (
          <button
            key={type}
            type="button"
            className={`fuel-option ${selected === type ? 'active' : ''}`}
            onClick={() => setSelected(type)}
          >
            {type}
          </button>
        ))}
      </div>
    </>
  );
}

// React State helper for priority selector in form
function UnifiedPrioritySelector() {
  const [selected, setSelected] = useState(Priority.MEDIUM);
  return (
    <>
      <input type="hidden" name="priority" value={selected} />
      <div className="priority-selector">
        <button
          type="button"
          className={`priority-option ${selected === Priority.LOW ? 'active low' : ''}`}
          onClick={() => setSelected(Priority.LOW)}
        >
          LOW
        </button>
        <button
          type="button"
          className={`priority-option ${selected === Priority.MEDIUM ? 'active medium' : ''}`}
          onClick={() => setSelected(Priority.MEDIUM)}
        >
          MEDIUM
        </button>
        <button
          type="button"
          className={`priority-option ${selected === Priority.HIGH ? 'active high' : ''}`}
          onClick={() => setSelected(Priority.HIGH)}
        >
          HIGH
        </button>
      </div>
    </>
  );
}
